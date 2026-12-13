import { Outlet } from "react-router-dom";
import Header from "../../components/ui/header/Header";
import Footer from "../../components/ui/footer/Footer";

/**
 * Головний макет сторінки та її компонентів, необхідні для відображення на кожній сторінці застосунку
 */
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