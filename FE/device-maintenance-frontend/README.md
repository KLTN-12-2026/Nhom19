# device-maintenance-frontend

Frontend quản lý bảo trì thiết bị (Create React App). File gốc được giữ nguyên; các thư mục bên dưới được bổ sung.

- `public/`: file tĩnh (HTML, favicon, manifest)
- `src/api/`: gọi API Spring Boot
- `src/assets/`: ảnh, icon, CSS tĩnh
- `src/components/`: component dùng lại (`common`, `layout`, `ui`)
- `src/hooks/`: custom React hooks
- `src/layouts/`: layout dùng chung
- `src/pages/`: các trang giao diện
- `src/routes/`: cấu hình định tuyến
- `src/context/`: context dùng chung
- `src/utils/`: hàm tiện ích
- `src/App.js`: component gốc (tương đương App.jsx)
- `src/index.js`: điểm vào ứng dụng (tương đương main.jsx)
- `.env`: biến môi trường (URL backend)

# Getting Started with Create React App

This project was bootstrapped with [Create React App](https://github.com/facebook/create-react-app).

## Available Scripts

In the project directory, you can run:

### `npm start`

Runs the app in the development mode.\
Open [http://localhost:3000](http://localhost:3000) to view it in your browser.

The page will reload when you make changes.\
You may also see any lint errors in the console.

### `npm test`

Launches the test runner in the interactive watch mode.\
See the section about [running tests](https://facebook.github.io/create-react-app/docs/running-tests) for more information.

### `npm run build`

Builds the app for production to the `build` folder.\
It correctly bundles React in production mode and optimizes the build for the best performance.

The build is minified and the filenames include the hashes.\
Your app is ready to be deployed!

See the section about [deployment](https://facebook.github.io/create-react-app/docs/deployment) for more information.

### `npm run eject`

**Note: this is a one-way operation. Once you `eject`, you can't go back!**

If you aren't satisfied with the build tool and configuration choices, you can `eject` at any time. This command will remove the single build dependency from your project.

Instead, it will copy all the configuration files and the transitive dependencies (webpack, Babel, ESLint, etc) right into your project so you have full control over them. All of the commands except `eject` will still work, but they will point to the copied scripts so you can tweak them. At this point you're on your own.

You don't have to ever use `eject`. The curated feature set is suitable for small and middle deployments, and you shouldn't feel obligated to use this feature. However we understand that this tool wouldn't be useful if you couldn't customize it when you are ready for it.

## Learn More

### Quét QR thiết bị trên điện thoại

- Đăng nhập, mở `/devices/lookup`, bấm **Quét bằng camera** và cho phép truy cập camera. Khi đọc được QR, ứng dụng dừng camera và gọi `GET /api/v1/equipment/code?code=...` bằng token đăng nhập.
- Camera trực tiếp cần website chạy trên **HTTPS với chứng chỉ được thiết bị tin cậy**. `http://localhost:3000` dùng được trên máy đang chạy frontend; điện thoại mở `http://192.168.x.x:3000` không có ngoại lệ localhost. Để kiểm tra bằng điện thoại trước khi deploy, dùng một địa chỉ HTTPS hợp lệ trỏ về môi trường phát triển.
- Nếu bị chặn quyền: mở quyền của trang cạnh thanh địa chỉ, đặt Camera thành Cho phép; kiểm tra quyền camera của Chrome/Safari trong cài đặt hệ điều hành; bấm **Thử lại camera**. Website không tự bật được quyền đã bị từ chối.
- **Chọn ảnh QR** dùng ảnh có sẵn để đọc QR và gọi cùng API tra cứu, không tải ảnh lên backend.
- Khi deploy, có thể để `REACT_APP_API_URL` trống và cấu hình reverse proxy cùng domain chuyển `/api/` sang backend. `proxy` trong `package.json` chỉ phục vụ `npm start`. Nếu dùng API domain riêng, đặt `REACT_APP_API_URL=https://<api-domain>` trước khi build và cấu hình CORS backend cho origin HTTPS của frontend. Không dùng URL API `localhost` hoặc HTTP từ trang HTTPS trên điện thoại.
- Nếu host cấu hình `Permissions-Policy`, bảo đảm camera không bị vô hiệu hóa (ví dụ cho cùng origin: `camera=(self)`). Nên mở website trực tiếp trong Chrome/Safari khi thử camera.

Tài liệu: [getUserMedia](https://developer.mozilla.org/en-US/docs/Web/API/MediaDevices/getUserMedia), [HTML capture](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Attributes/capture).

You can learn more in the [Create React App documentation](https://facebook.github.io/create-react-app/docs/getting-started).

To learn React, check out the [React documentation](https://reactjs.org/).

### Code Splitting

This section has moved here: [https://facebook.github.io/create-react-app/docs/code-splitting](https://facebook.github.io/create-react-app/docs/code-splitting)

### Analyzing the Bundle Size

This section has moved here: [https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size](https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size)

### Making a Progressive Web App

This section has moved here: [https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app](https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app)

### Advanced Configuration

This section has moved here: [https://facebook.github.io/create-react-app/docs/advanced-configuration](https://facebook.github.io/create-react-app/docs/advanced-configuration)

### Deployment

This section has moved here: [https://facebook.github.io/create-react-app/docs/deployment](https://facebook.github.io/create-react-app/docs/deployment)

### `npm run build` fails to minify

This section has moved here: [https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify](https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify)
