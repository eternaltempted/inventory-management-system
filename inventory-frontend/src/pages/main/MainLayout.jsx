import { Outlet } from "react-router-dom";
import Header from "../../components/ui/header/Header";
import Footer from "../../components/ui/footer/Footer";

export default function MainLayout() {
    return (
        <div className="min-h-screen flex flex-col">
            <Header />

            <main className="flex-1">
                <Outlet />
            </main>

            <Footer />
        </div>
    );
}