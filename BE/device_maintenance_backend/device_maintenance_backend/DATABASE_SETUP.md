# Database initialization

The application uses versioned Flyway migrations:

- `V1__create_all_tables.sql`: all 22 current business tables, fields, indexes, checks and foreign keys. Flyway manages its own history table.
- `V2__insert_apartment_data.sql`: roles, four existing account identities, apartment equipment and linked maintenance records. Password hashes are retained; token versions invalidate sessions issued before reset.
- `V3__add_account_avatars_and_device_images.sql`: stored images and optional avatar/device image references. Both reference columns explicitly use the image table's `utf8mb4_0900_ai_ci` collation because existing account tables may use `utf8mb4_0900_as_ci`.
- `V4__daily_work_and_six_month_maintenance.sql`: work dates and a technician/date index; existing owned equipment without a live plan receives a six-month maintenance cycle. New equipment receives its plan in the same transaction as creation. Existing live plans and maintenance history are retained.

- `V5__repair_feedback_criteria.sql`: optional quality, timeliness, attitude and expertise ratings on repair feedback.
- `V6__allow_ai_sessions_before_maintenance_requests.sql`: equipment-linked AI sessions with an optional repair request and independent self-repair outcomes; existing diagnosis history is retained.
- `V7__serialize_ai_message_turns.sql`: expiring message reservations and an index for chronological conversation reads. Reservations are committed before Gemini is called; no database transaction is held during the provider call. Both messages are committed together only after a valid response.
- `V9__add_ai_image_attachments.sql`: private AI image metadata linked to sessions, USER messages and the existing UUID-keyed `uploaded_images` BLOB storage; existing conversations remain unchanged.
- `V8__allow_general_ai_conversations.sql`: makes `ai_sessions.equipment_id` nullable for general conversations. Existing equipment links, messages, repair links, self-repair outcomes and foreign keys are preserved. `POST /api/v1/ai/sessions` accepts `{}` for general chat or `{ "equipmentId": 15 }` for equipment diagnosis; the latter retains equipment access/status checks. Both require USER/TECHNICIAN JWT authorization and private session ownership.

On a fresh empty database, normal startup applies all migrations through V14. The existing local business schema was verified against V1 before being baselined at version 1, then V2 was applied. Earlier history was privately backed up before replacement. Do not repeat a baseline reset against a populated database.

## Resident apartments (V14)

Restart the backend to apply `V14__assign_resident_apartments.sql` through Flyway. This adds `locations.is_apartment`, `user.apartment_id`, a foreign key, and a unique constraint enforcing one resident account per apartment. It provisions 50 named apartments separately from existing room locations. The known demo residents `trung123` and `vandiep` are assigned A101 and B202; assign apartments manually to any other existing residents before creating equipment for them. Existing equipment locations and maintenance history are preserved.

Account forms show apartment names, offering vacant apartments and the account's current apartment when editing. Admin and technician accounts do not occupy apartments. Locking an account keeps its apartment reserved; deleting it or changing its role away from resident releases the apartment.

New equipment receives its owner's apartment from the backend, ignoring a client-provided location. Changing the owner assigns the new owner's apartment. Changing a resident's apartment does not move existing equipment; editing other equipment fields preserves its installed location. Use the existing location transfer action to move installed equipment explicitly.

Roles: 1 apartment owner, 2 administrator, 3 technician. Accounts: admin, trungml, trung123, vandiep. Each of the two residents owns twelve appliances. Unique immutable equipment codes give separate QR codes to appliances sharing the same name. Technicians receive dated work assignments. Equipment may optionally reserve a preferred technician for its future six-month maintenance.

Automatic administrator creation remains disabled (`app.bootstrap.admin.enabled=false`); V2 provides the initial accounts.

Private backups and preparation tools are under the ignored build directory. Applied V1/V2 must stay unchanged; later changes require new migration versions.

## Gemini live verification

The backend imports its local `.env` without tracking it in Git. `GEMINI_API_KEY` supplies the credential and `GEMINI_MODEL` selects the model. The verified local model is `gemini-3.5-flash-lite`: `gemini-3.5-flash` was listed by the key, but real conversation requests timed out and Google REST also returned `503 UNAVAILABLE` with a high-demand message. DNS, TLS and the key were verified independently; no proxy or SSL bypass is required.

Gemini transport diagnostics log exception class names only. SDK call timeouts (`InterruptedIOException: timeout`) map to HTTP 504; provider overload remains a reported provider error, rather than a fabricated response.


## API 50: private multimodal conversations

`POST /api/v1/ai/sessions/{sessionId}/attachments` accepts multipart `file` (one PNG/JPEG) and optional `message` (maximum 4000 characters). The response includes `attachmentId`, `userMessageId`, assistant `messageId`, media metadata and the real assistant text. The same multipart input is also accepted at API 48 `POST /api/v1/ai/sessions/{sessionId}/messages`; its existing JSON text input is unchanged. General sessions accept images unrelated to equipment. Equipment sessions still validate ownership, deletion and ACTIVE status.

The reservation transaction finishes before decoding the image and calling Gemini. `AiImageReader` reuses `ImageReaderService` to verify actual format, MIME, dimensions (maximum 4096 per side and 16 million pixels), decoded content and size, then re-encodes without client metadata. Unsupported media returns 415, invalid image/name 400, oversized image 413. JPEG/PNG are supported; WEBP is deliberately rejected until the image decoder supports it.

`GeminiClient` uses Spring AI 2.0.2 `UserMessage` with `Media` backed by actual image bytes. A single system instruction combines the existing role with image safety guidance. The real model remains configured by `GEMINI_MODEL`; no credential/model change is necessary. The live test proved `gemini-3.5-flash-lite` reads a random code contained only in image pixels and remembers it on a follow-up.

After a valid provider response, `AiMessageStore.completeImage` commits the USER message, UUID image BLOB, attachment and ASSISTANT message together and releases the lease. Provider or transaction failure leaves no uploaded image/file to clean up. Text and image sends share the same reservation. No database transaction is held during the Gemini request. Restart/deployment durability uses the existing persistent MySQL database, so no local upload directory or Railway filesystem volume is required. Back up `uploaded_images` with the other business tables.

API 49 includes `attachments` on each history item (empty for text-only messages). Each attachment has an authenticated URL at `GET /api/v1/ai/sessions/{sessionId}/attachments/{attachmentId}`. Only the session creator can read it; it is never a public static URL. Storage UUIDs are not returned. Responses use no-store and nosniff headers.

Follow-up text uses stored USER/ASSISTANT context. When the question mentions an image/photo (Vietnamese or English), the newest related image within the existing bounded history is replayed with its original USER message. Older images are not all retransmitted. For an image outside that history window, upload it again. Plain questions about earlier instructions use text history without image bytes.

Configuration: `AI_IMAGE_MAX_BYTES=5242880` defaults to 5 MiB. The existing `spring.servlet.multipart.max-file-size=10MB` and `max-request-size=11MB` are upper servlet limits; adjust those separately if raising the application limit. The current frontend accepts up to 5 MiB. `GEMINI_API_KEY` and `GEMINI_MODEL` retain their existing values; never put the key in frontend variables.

Postman:
1. Use USER/TECHNICIAN Bearer JWT.
2. POST `/api/v1/ai/sessions` with JSON `{ "equipmentId": 15 }`, or `{}` for a general session; keep the returned session ID.
3. POST `/api/v1/ai/sessions/{id}/attachments`, Body > form-data: `file` of type File, `message` of type Text (optional). Let Postman set the multipart boundary.
4. Expect HTTP 200 with actual assistant content. GET `/api/v1/ai/sessions/{id}/messages` to see both messages and attachment metadata.
5. POST `/api/v1/ai/sessions/{id}/messages` with JSON `{ "message": "Giải thích bước thứ hai trong hướng dẫn vừa rồi" }`; use the same ID to retain context. To send another image in API 48, switch that request to form-data.

The opt-in `GeminiLiveIntegrationTest.realImageUnderstandingAndFollowUpPersistPrivately` creates a visual test fixture whose random code is not in the request text/name, verifies API 50 HTTP 200, reads the protected image, asks API 48 to re-inspect the image and checks a separate general session's multipart API 48. It preserves real MySQL records. Report: `build/api50-live-verification.xml`.

Frontend: `/maintenance-requests/new` analyses an uploaded damage image after device confirmation and displays real results without navigating away. The follow-up button opens the same session. The AI chat composer accepts an optional image for general or equipment conversations and displays persisted images using authenticated blob downloads.


## Unified diagnosis and repair decision

V10 adds repair_title/repair_description and repair_ready (default false) to ai_sessions. No further schema change is needed for guidance-based repair requests.

The creation page only asks for a description and optional image. `POST /api/v1/ai/sessions/{id}/diagnosis` accepts multipart description (up to 3500) and optional file; at least one is required. A client title is not used. Gemini generates guidance (the complete safe inspection/handling instructions, up to 10000 characters), title (a short main idea from those instructions), ready and question. The backend sets response description and stored repair_description to the full guidance exactly, rather than an independent summary. The title, guidance and readiness are stored atomically with the USER/ASSISTANT conversation and optional image.

Unrelated or meaningless descriptions are ignored when the image supplies enough useful symptoms. If neither image nor description supplies enough information, ready=false and Gemini asks for clarification; the frontend disables repair submission. Visual observations are distinguished from possible causes. Suggested steps are never presented as steps the user has confirmed performing.

After diagnosis, the user can continue chat, confirm self-resolution or preview a repair request. `POST /api/v1/ai/sessions/{id}/self-resolve` JSON `{ "resolution": "Actual steps confirmed by the user" }` closes the session, records self_resolved/resolution/resolved_at and creates no maintenance request.

`POST /api/v1/ai/sessions/{id}/repair-request` accepts no content parameters (the frontend sends `{}`). The server reads the generated title and full guidance from the stored session, uses the existing maintenance service and all its ownership/calendar checks, links request_id and closes the session atomically. Supplied title/description replacements are ignored. The preview displays these fields without edit controls, so the request matches the generated instructions. The session must have a ready diagnosis. Both outcome actions require the owning USER, reject active message reservations and retain existing conversations. Repeating the same successful action returns the existing outcome/request rather than creating a duplicate.

Changing the description or image invalidates the displayed result, requiring a new analysis before submission. To correct the generated guidance, update those inputs and analyse again. After later chat adds information, return to the diagnosis form and analyse the updated description to regenerate the proposal.

Verification: `build/ai-guidance-repair-live-verification.xml` records real Gemini results for useful descriptions, meaningless input requiring clarification and an irrelevant description with useful symptoms in a synthetic image. It verifies full guidance is preserved in MySQL and that self-resolution creates no repair request. Tests retain their live MySQL records. Database integration tests verify stored title/guidance are used even when a client supplies different request content, plus duplicate submission and ownership checks.


## Account-scoped conversational name memory

V11 adds nullable ai_preferred_name and ai_name_updated_at to the existing user table, preserving all histories and account/profile identity. AiPersonalMemoryService recognises explicit introductions such as `T?i t?n l? dieplientu`, `M?nh t?n l? Nguy?n V?n ?i?p`, `T?n t?i l? ?i?p` and `My name is Diep`. It does not infer names from assistant responses, third-person examples or the question `T?n t?i l? g??`. The user's profile full_name and username are not overwritten.

Only successful general conversation turns update this memory, in the same transaction as USER/ASSISTANT messages. A failed/expired/provider-error turn never changes the remembered name. Updates use the incoming turn timestamp so an older concurrent response cannot replace a newer introduction. General text and image conversations receive the name as labelled data within their single system instruction. Historical images, diagnosis information and other users' messages are not copied into new sessions. Equipment diagnosis prompts keep their existing isolation.

Existing general introductions can also be recovered after upgrade from the latest 100 introduction-related USER messages for the same account. Explicitly remembered names persist independently of the normal bounded conversation window. This version shares the self-introduced name across sessions; it does not promise unlimited recall of every statement or a full cross-session transcript. API 49 continues to return each session's own saved history.

Regression tests cover new-session recall, account isolation, older history recovery, name corrections and failure behavior. `build/ai-personal-memory-live-verification.xml` verifies real Gemini HTTP 200 replies in two distinct sessions: an introduction followed by a new session asking the name, plus durable MySQL storage. The opt-in live test retains its records like the other Gemini verification tests. Restart the backend after deployment so Flyway applies V11 and the running process uses the new memory behavior.
