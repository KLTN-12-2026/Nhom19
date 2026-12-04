package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.repository.AiMessageRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional
public class AiPersonalMemoryService {
    // Only explicit first-person introductions; never infer names from assistant replies or third parties.
    private static final Pattern INTRODUCTION=Pattern.compile(
            "(?iu)^(?:xin chào[!,]?\\s*|chào[!,]?\\s*|hello[!,]?\\s*)?(?:(?:tôi|mình|tớ|em)\\s+tên(?:\\s+là)?|tên\\s+(?:tôi|mình|tớ|em)(?:\\s+là)?|my\\s+name\\s+is)\\s*[:=]?\\s+([\\p{L}\\p{N}][\\p{L}\\p{N}_ \\-]{0,99})");
    private final UserRepository users;
    private final AiMessageRepository messages;
    public AiPersonalMemoryService(UserRepository users,AiMessageRepository messages){this.users=users;this.messages=messages;}

    static Optional<String> declaredName(String message){
        if(message==null)return Optional.empty();
        var match=INTRODUCTION.matcher(message.strip());
        if(!match.find())return Optional.empty();
        String name=match.group(1).split("(?iu)\\s+(?:và|hãy|nhé|nhớ|please|and|remember)\\b",2)[0].strip();
        if(java.util.Set.of("gì","ai","what","who").contains(name.toLowerCase(java.util.Locale.ROOT)))return Optional.empty();
        if(name.isBlank()||name.split("\\s+").length>6)return Optional.empty();
        return Optional.of(name);
    }

    @Transactional(readOnly=true)
    public String nameFor(long userId){
        var user=users.findById(userId).orElseThrow();
        if(user.getAiNameUpdatedAt()!=null)return user.getAiPreferredName();
        // Support introductions already saved before this feature, without sending old sessions to Gemini.
        for(var message:messages.findNameDeclarations(userId,PageRequest.of(0,100))){
            var name=declaredName(message.getContent());
            if(name.isPresent())return name.get();
        }
        return null;
    }

    public void remember(long userId,String message,Instant receivedAt){
        declaredName(message).ifPresent(name->users.rememberAiName(userId,name,receivedAt));
    }
}
