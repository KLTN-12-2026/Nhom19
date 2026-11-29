// Folder routes: cấu hình định tuyến React Router.
// File này khai báo đường dẫn và component tương ứng.

import { Route, Routes } from "react-router-dom";
import AuthLayout from "../layouts/AuthLayout";
import MainLayout from "../layouts/MainLayout";
import Dashboard from "../pages/Dashboard";
import Devices from "../pages/Devices";
import Home from "../pages/Home";
import Login from "../pages/Login";
import ForgotPassword from "../pages/Login/ForgotPassword";
import NotFound from "../pages/NotFound";
import RequireAuth from "../components/common/RequireAuth";
import Profile from "../pages/Profile";
import Accounts from "../pages/Accounts";
import DeviceDetail from "../pages/Devices/DeviceDetail";
import DeviceLookup from "../pages/Devices/DeviceLookup";
import Catalogs from "../pages/Catalogs";
import CategoryDetail from "../pages/Catalogs/CategoryDetail";
import Maintenance from "../pages/Maintenance";
import RequestDetail from "../pages/Maintenance/RequestDetail";
import Schedules from "../pages/Schedules";
import MaintenanceCalendar from "../pages/Schedules/Calendar";

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<Login />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
      </Route>

      <Route path="/" element={<Home />} />
      <Route element={<RequireAuth />}>
        <Route element={<MainLayout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/devices" element={<Devices />} />
          <Route path="/devices/lookup" element={<DeviceLookup />} />
          <Route path="/devices/:id" element={<DeviceDetail />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/accounts" element={<Accounts />} />
          <Route path="/catalogs" element={<Catalogs />} />
          <Route path="/catalogs/categories/:id" element={<CategoryDetail />} />
          <Route path="/maintenance-requests" element={<Maintenance />} />
          <Route path="/maintenance-requests/:id" element={<RequestDetail />} />
          <Route path="/maintenance-schedules" element={<Schedules />} />
          <Route path="/maintenance-schedules/calendar" element={<MaintenanceCalendar />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
