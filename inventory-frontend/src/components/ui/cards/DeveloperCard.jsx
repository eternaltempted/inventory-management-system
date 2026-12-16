import Modal from "../../modals/Modal"

/**
 * Картка про розробника та продукт
 * @param isOpen - визначає статус модального вікна (за замовчуванням - false)
 * @param onClose - обробник дії закриття модального вікна
 */
export default function DeveloperCard({isOpen, onClose}) {
   return <>
    <Modal
        isOpen={isOpen}
        onClose={onClose}
        title="Про продукт"
        titleStyle="text-primary"
        >
        <div className="text-[14px] flex flex-col gap-2">
            <div className="flex flex-row gap-2">
            <h3 className="font-semibold">Тема:</h3>
            <p>
                Робота з базою даних про рух матеріалів на торгівельно-логістичному
                підприємстві
            </p>
            </div>
            <div className="flex flex-row gap-2">
            <h3 className="font-semibold">Мета:</h3>
            <p>
                Програмний продукт для автоматизації обліку приймання, зберігання,
                відвантаження товарів та управління складськими залишками на основі бази
                даних.
            </p>
            </div>
            <div className="flex flex-row gap-2">
            <h3 className="font-semibold">Версія застосунку:</h3>
            <span className="badge badge-primary">v1.0.0</span>
            </div>
            <div className="flex flex-row gap-2">
            <h3 className="font-semibold">Розробник:</h3>
            <p>undefined</p>
            </div>
            <div className="flex flex-col gap-2">
            <h3 className="font-semibold">Технологічний стек:</h3>
            <p>Серверна частина застосунку</p>

            <div className="flex flex-wrap gap-2 justify-items-start">
                <div className="badge badge-neutral badge-outline">Java</div>
                <div className="badge badge-neutral badge-outline">PostgreSQL</div>
                <div className="badge badge-neutral badge-outline">Spring Boot</div>
                <div className="badge badge-neutral badge-outline">Spring Data JPA</div>
                <div className="badge badge-neutral badge-outline">Spring Security</div>
                <div className="badge badge-neutral badge-outline">Spring Caching</div>
                <div className="badge badge-neutral badge-outline">Hibernate ORM</div>
                <div className="badge badge-neutral badge-outline">Flyway</div>
                <div className="badge badge-neutral badge-outline">JJWT</div>
            </div>
            </div>
            <p>Клієнтська частина застосунку</p>

            <div className="flex flex-wrap gap-2 justify-items-start">
            <div className="badge badge-neutral badge-outline">HTML</div>
            <div className="badge badge-neutral badge-outline">CSS</div>
            <div className="badge badge-neutral badge-outline">JavaScript</div>
            <div className="badge badge-neutral badge-outline">Vite</div>
            <div className="badge badge-neutral badge-outline">Node.js</div>
            <div className="badge badge-neutral badge-outline">React</div>
            <div className="badge badge-neutral badge-outline">Tailwind CSS</div>
            <div className="badge badge-neutral badge-outline">DaisyUI</div>
            <div className="badge badge-neutral badge-outline">Recharts</div>
            <div className="badge badge-neutral badge-outline">Tabler</div>
            </div>
        </div>
    </Modal>
   </> 
}