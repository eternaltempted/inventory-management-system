import { Routes, Route } from "react-router-dom";

import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import ProtectedRoute from "./components/ProtectedRoute";
import ProductPage from "./pages/catalog/ProductPage";
import CategoryPage from "./pages/catalog/CategoryPage";
import MeasurePage from "./pages/catalog/MeasurePage";
import MainLayout from "./pages/MainLayout";

export default function App() {
    return (
        <Routes>

            <Route path="/login" element={<LoginPage/>}/>

            <Route element={<ProtectedRoute/>}>
                <Route element={<MainLayout/>}>
                    <Route path="/" element={<DashboardPage/>}/>
                    <Route path="/products" element={<ProductPage/>}/>
                    <Route path="/categories" element={<CategoryPage/>}/>
                    <Route path="/measures" element={<MeasurePage/>}/>
                </Route>
            </Route>


            
        </Routes>
    )
}