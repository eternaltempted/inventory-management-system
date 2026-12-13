import { Navigate, Outlet } from "react-router-dom";
import AuthService from "../services/core/AuthService";

/**
 * Здійснює захист від несанкційованого доступу до сторінок підприємства 
 * після виходу з облікового запису.
 */
export default function ProtectedRoute() {
    return AuthService.isAuthenticated() 
        ? <Outlet/> 
        : <Navigate to="/login" replace />; 
}