import { IconPackages} from "@tabler/icons-react";
import { Link } from "react-router-dom";
import UserMenu from "./UserMenu";
import { useState } from "react";
import UserSettingsModal from "./UserSettingsModal";

export default function Header() {

    const [showSettings, setShowSettings] = useState(false);

    return <>

        <UserSettingsModal
                isOpen={showSettings}
                onClose={() => setShowSettings(false)}
            />

        <div className="navbar bg-base-100 shadow-sm px-6">

            <div className="navbar-start">
                <Link to="/" className="text-xl font-bold">
                    <div className="flex flex-row gap-2 items-center">
                        <IconPackages stroke={1.5}/>
                        <span>IMS</span>
                    </div>
                </Link>

                <div className="dropdown lg:hidden ml-2">
                    <div tabIndex={0} role="button" className="btn btn-ghost">
                        ☰
                    </div>

                    <ul className="menu menu-sm dropdown-content bg-base-100 rounded-box z-10 mt-3 w-52 p-2 shadow">
                        <li><Link to="/">Дашборд</Link></li>
                        <li><Link to="/inventory">Інвентар</Link></li>
                        <li><Link to="/inbound-receipts">Надходження</Link></li>
                        <li><Link to="/outbound-receipts">Відвантаження</Link></li>
                        <li><Link to="/products">Товари</Link></li>
                    </ul>
                </div>
            </div>

            <div className="navbar-center hidden lg:flex">
                <ul className="menu menu-horizontal px-1">
                    <li><Link to="/">Дашборд</Link></li>
                    <li><Link to="/inventory">Інвентар</Link></li>
                    <li><Link to="/inbound-receipts">Надходження</Link></li>
                    <li><Link to="/outbound-receipts">Відвантаження</Link></li>
                    <li><Link to="/products">Товари</Link></li>
                </ul>
            </div>
            <UserMenu onOpenSettings={() => setShowSettings(true)}/>
        </div>
    </>
}