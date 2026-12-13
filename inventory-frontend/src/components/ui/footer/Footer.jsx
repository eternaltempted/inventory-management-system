import { useEffect, useState } from "react";
import DeveloperCard from "../cards/DeveloperCard";

/**
 * Футер з автоматичним підрахунком поточного часу (реалізацію здійснено через useEffect() та useState())
 * та відображенням основної інформації про проєкт з можливістю відкрити модальне вікно про проєкт
 */
export default function Footer() {
    const [time, setTime] = useState(new Date());
    const [modalView, setModalView] = useState(false);

    useEffect(() => {
        const interval = setInterval(() => {
            setTime(new Date());
        }, 1000);

        return () => clearInterval(interval);
    }, []);

    return (<>
        <footer className="bg-base-100 px-8 py-4 shadow-[0_-3px_12px_rgba(0,0,0,0.05)] relative z-10">
            <div className="flex flex-col sm:flex-row justify-between items-center gap-3">

                <div className="text-xs text-base-content/50 cursor-pointer" onClick={() => setModalView(true)}>
                    <span className="font-semibold text-base-content/80">
                        IMS
                    </span>
                    <span className="mx-2">·</span>
                    Система управління складськими запасами
                </div>

                <div className="flex items-center gap-5 text-xs text-base-content/50">
                    <span>
                        {time.toLocaleTimeString("uk-UA")}
                    </span>

                    <span className="text-base-content/20">|</span>

                    <span>v1.0.0</span>

                    <span className="text-base-content/20">|</span>

                    <span>© {new Date().getFullYear()}</span>
                </div>

            </div>
        </footer>

        <DeveloperCard 
            isOpen={modalView}
            onClose={()=>setModalView(false)}
        />
    </>
    );
}