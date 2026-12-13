import { Routes, Route } from "react-router-dom";

import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/main/DashboardPage";
import ProtectedRoute from "./components/ProtectedRoute";
import ProductPage from "./pages/catalog/ProductPage";
import CategoryPage from "./pages/catalog/CategoryPage";
import MeasurePage from "./pages/catalog/MeasurePage";
import MainLayout from "./pages/main/MainLayout";
import StockPage from "./pages/stock/StockPage";
import InboundReceiptPage from "./pages/receipt/InboundReceiptPage";
import CounterpartyPage from "./pages/user/CounterpartyPage";
import OutboundReceiptPage from "./pages/receipt/OutboundReceiptPage";

/**
 * Маршрутизація між сторінками застосунку
 */
export default function App() {
    return (
        <Routes>

            <Route path="/login" element={<LoginPage/>}/>

            <Route element={<ProtectedRoute/>}>
                <Route element={<MainLayout/>}>
                    <Route path="/" element={<DashboardPage/>}/>
                    <Route path="/inventory" element={<StockPage/>}/>
                    <Route path="/products" element={<ProductPage/>}/>
                    <Route path="/categories" element={<CategoryPage/>}/>
                    <Route path="/measures" element={<MeasurePage/>}/>
                    <Route path="/inbound-receipts" element={<InboundReceiptPage/>}/>
                    <Route path="/outbound-receipts" element={<OutboundReceiptPage/>}/>
                    <Route path="/counterparties" element={<CounterpartyPage/>}/>
                </Route>
            </Route>


            
        </Routes>
    )
}