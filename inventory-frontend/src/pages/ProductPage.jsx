import { useEffect, useState } from "react";
import Header from "../components/header/Header";
import Table from "../components/ui/Table";
import ProductService from "../services/ProductService";
import ProductMapper from "../components/mappers/catalog/ProductMapper";
import FormModal from "../components/modals/FormModal";
import ConfirmModal from "../components/modals/ConfirmModal";
import CategoryMapper from "../components/mappers/catalog/CategoryMapper";
import MeasureMapper from "../components/mappers/catalog/MeasureMapper";
import Notification from "../components/toasts/Notification";

export default function ProductPage() {

    const [rows, setRows] = useState([]);
    const cols = ["ID", "Код SKU", "Назва", "Опис товару", "Категорія", "Одиниця виміру", "Ціна за одиницю"]

    const [showProductCreateModal, setShowProductCreateModal] = useState(false);
    const [closeModal, setCloseModal] = useState(false);
    const [notification, setNotification] = useState(null);

    const [categories, setCategories] = useState([]);
    const [measures, setMeasures] = useState([]);

    const [productData, setProductData] = useState({
        sku: "",
        name: "",
        description: "",
        categoryId: "",
        unitMeasureId: "",
        unitPrice: "",
        abcClassification: null,
        isFragile: false,
        containsToxicSubstance: false,
        isTemperatureSensitive: false,
        requiresExpiryControl: false
    });

    useEffect(() => {
        async function loadData() {
            try {
                const [products, categoriesData, measuresData] = await Promise.all([
                    ProductService.getProducts(),
                    ProductService.getCategories(),
                    ProductService.getUnitMeasures()
                ]);

                const mappedCategories = CategoryMapper.from(categoriesData);
                const mappedMeasures = MeasureMapper.from(measuresData);

                setRows(ProductMapper.toTableRows(products));
                setCategories(mappedCategories);
                setMeasures(mappedMeasures);
            } catch (error) {
                console.error(error);
            }
        }

        loadData();
    }, []);

    const handleCreateProduct = async () => {
        try {

            const req = ProductMapper.toCreateRequest(productData);
            await ProductService.createProduct(req);

            setShowProductCreateModal(false);
            setProductData(ProductMapper.toFormData());


            const products = await ProductService.getProducts();
            setRows(ProductMapper.toTableRows(products));

            setNotification({
                type: "success",
                message: `Товар ${productData.sku} успішно створено`
            });
        } catch (error) {
            setNotification({
                type: "error",
                message: error.message,
                errors: error.errors
            });
        }
    }

    const handleModalClose = () => {
        setCloseModal(false);
        setProductData(ProductMapper.toFormData());
        setShowProductCreateModal(false);
    }


    return <>

        {notification && (
            <Notification 
                message={notification.message} 
                errors={notification.errors}
                type={notification.type} 
                onClose={() => setNotification(null)}/>
        )}

        <FormModal
            isOpen={showProductCreateModal}
            title="Додавання товару"
            description="Вкажіть деталі про товар, який бажаєте додати"
            onSubmit={handleCreateProduct}
            onClose={() => setCloseModal(true)}
        >
            <div className="flex flex-col gap-6">

                {/* Основна інформація */}
                <section>
                    <h2 className="text-base font-semibold text-base-content mb-3">
                        Основна інформація
                    </h2>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-4 gap-y-3">

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">SKU</legend>
                            <input
                                type="text"
                                className="input input-bordered w-full"
                                value={productData.sku}
                                onChange={(e) => setProductData({
                                    ...productData,
                                    sku: e.target.value
                                })}
                                required
                                placeholder="Наприклад, SKU-0001"
                            />
                        </fieldset>

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">Назва товару</legend>
                            <input
                                type="text"
                                className="input input-bordered w-full"
                                value={productData.name}
                                onChange={(e) => setProductData({
                                    ...productData,
                                    name: e.target.value
                                })}
                                required
                                placeholder="Введіть назву"
                            />
                        </fieldset>

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">Опис товару</legend>
                            <textarea
                                className="textarea textarea-bordered w-full"
                                value={productData.description ?? ""}
                                onChange={(e) => setProductData({
                                    ...productData,
                                    description: e.target.value
                                })}
                                placeholder="Короткий опис товару"
                                rows={2}
                            />
                            <p className="label">Необов'язково</p>
                        </fieldset>

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">Категорія товару</legend>
                            <select
                                className="select select-bordered w-full"
                                value={productData.categoryId}
                                onChange={(e) => setProductData(prev => ({
                                    ...prev,
                                    categoryId: Number(e.target.value)
                                }))}
                                required
                            >
                                <option value="" disabled>Оберіть категорію</option>
                                {categories.map(category => (
                                    <option key={category.id} value={category.id}>
                                        {category.title}
                                    </option>
                                ))}
                            </select>
                        </fieldset>

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">Одиниця виміру</legend>
                            <select
                                className="select select-bordered w-full"
                                value={productData.unitMeasureId}
                                onChange={(e) => {
                                    setProductData(prev => ({
                                        ...prev,
                                        unitMeasureId: Number(e.target.value)
                                    }));
                                }}
                                required
                            >
                                <option value="" disabled>Оберіть одиницю виміру</option>
                                {measures.map(measure => (
                                    <option key={measure.id} value={measure.id}>
                                        {measure.measureName} ({measure.measureSymbol})
                                    </option>
                                ))}
                            </select>
                        </fieldset>

                        <fieldset className="fieldset">
                            <legend className="fieldset-legend">Ціна за одиницю</legend>
                            <input
                                type="number"
                                min="0"
                                step="0.01"
                                className="input input-bordered w-full"
                                value={productData.unitPrice}
                                onChange={(e) => setProductData({
                                    ...productData,
                                    unitPrice: Number(e.target.value)
                                })}
                                required
                                placeholder="0.00"
                            />
                        </fieldset>

                    </div>
                </section>

                <div className="divider my-0" />

                {/* Умови зберігання */}
                <section>
                    <h2 className="font-semibold text-[#3d3c43] mb-3">
                        Умови зберігання
                    </h2>

                    <div className="flex flex-wrap gap-x-6 gap-y-3">
                        {[
                            ["isFragile", "Крихкий продукт"],
                            ["isTemperatureSensitive", "Чутливість до температур"],
                            ["containsToxicSubstance", "Вміст небезпечних речовин"],
                            ["requiresExpiryControl", "Контроль терміну придатності"]
                        ].map(([field, label]) => (
                            <label key={field} className="flex items-center gap-2 cursor-pointer">
                                <input
                                    type="checkbox"
                                    className="checkbox checkbox-sm"
                                    checked={productData[field]}
                                    onChange={(e) => setProductData({
                                        ...productData,
                                        [field]: e.target.checked
                                    })}
                                />
                                <span className="text-sm text-base-content">{label}</span>
                            </label>
                        ))}
                    </div>
                </section>

            </div>
        </FormModal>

        <ConfirmModal isOpen={closeModal}
                        title="Скасування змін"
                        description="Усі зміни, що були внесені до цієї форми не зберігаються. Чи бажаєте продовжити?"
                        onSubmit={handleModalClose}
                        onClose={() => setCloseModal(false)}>
        </ConfirmModal>

        <Header/>
            <div className="p-12 flex flex-col flex-wrap gap-12">
                <div className="flex flex-row justify-between">
                    <div className="flex flex-col">
                        <h2 className="text-xl font-bold">Товари</h2>
                        <p>Облік товарних позицій підприємства</p>
                    </div>
                    <div className="flex flex-row flex-wrap gap-4">
                        <button type="button" onClick={() => setShowProductCreateModal(true)} className="btn btn-primary">Додати товар</button>
                    </div>
                </div>

                <div className="py-4 bg-white rounded-sm px-8 border-solid border border-gray-300">
                    <div className="flex flex-row gap-4 py-4">
                        <label className="input">
                        <svg className="h-[1em] opacity-50" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">
                            <g
                            strokeLinejoin="round"
                            strokeLinecap="round"
                            strokeWidth="2.5"
                            fill="none"
                            stroke="currentColor"
                            >
                            <circle cx="11" cy="11" r="8"></circle>
                            <path d="m21 21-4.3-4.3"></path>
                            </g>
                        </svg>
                        <input type="search" required placeholder="Пошук" />
                        </label>
                    </div>
                    <Table
                    cols={cols}
                    rows={rows}
                    />
                </div>
            </div>
    </>
} 