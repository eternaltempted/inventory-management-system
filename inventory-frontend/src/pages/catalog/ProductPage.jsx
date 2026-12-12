import { useEffect, useState } from "react";
import Header from "../../components/header/Header";
import Table from "../../components/ui/Table";
import ProductService from "../../services/ProductService";
import ProductMapper from "../../components/mappers/catalog/ProductMapper";
import FormModal from "../../components/modals/FormModal";
import ConfirmModal from "../../components/modals/ConfirmModal";
import CategoryMapper from "../../components/mappers/catalog/CategoryMapper";
import MeasureMapper from "../../components/mappers/catalog/MeasureMapper";
import Notification from "../../components/toasts/Notification";

import useProductEventHandler from "../../hooks/catalog/useProductEventHandler";
import ProductForm from "../../components/forms/catalog/ProductForm";
import ProductDetails from "../../components/forms/catalog/ProductDetails";

export default function ProductPage() {

    const [rows, setRows] = useState([]);
    const cols = ["ID", "Код SKU", "Назва", "Опис товару", "Категорія", "Одиниця виміру", "Ціна за одиницю"]

    const [initialProductData, setInitialProductData] = useState(null);
    const [modalMode, setModalMode] = useState(null);
    const [showConfirmModal, setShowConfirmModal] = useState(false);

    const [searchValue, setSearchValue] = useState("");
    const filteredRows = rows.filter(row =>
        row.some(cell =>
            String(cell ?? "").toLowerCase()
            .includes(searchValue.toLowerCase())
        )
    );

    const [selectedProductId, setSelectedProductId] = useState(null);

    const [currentPage, setCurrentPage] = useState(1);
    const [itemsPerPage] = useState(10);

    const totalPages = Math.ceil(filteredRows.length / itemsPerPage);
    const startIndex = (currentPage - 1) * itemsPerPage;
    const currentRows = filteredRows.slice(
        startIndex,
        startIndex + itemsPerPage
    );
    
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

                const sortedById = [...products].sort((a, b) => a.id - b.id);

                setRows(ProductMapper.toTableRows(sortedById));
                setCategories(mappedCategories);
                setMeasures(mappedMeasures);
            } catch (error) {
                console.error(error);
            }
        }

        loadData();
    }, []);

    const {
        handleOpenCreateModal,
        handleCreateProduct,
        handleOpenEditModal,
        handleOpenViewModal,
        handleEditProduct,
        handleDeleteProduct,
        handleOpenDeleteModal
    } = useProductEventHandler({
        productData,
        setProductData,
        setRows,
        setNotification,
        setModalMode,
        setSelectedProductId,
        setInitialProductData
    });

    const isFormValid =
        productData.sku.trim() !== "" &&
        productData.name.trim() !== "" &&
        productData.categoryId !== "" &&
        productData.unitMeasureId !== "" &&
        productData.unitPrice !== "";


    const getVisiblePages = () => {
        const pages = [];
        const delta = 2;

        const start = Math.max(1, currentPage - delta);
        const end = Math.min(totalPages, currentPage + delta);

        if (start > 1) {
            pages.push(1);

            if (start > 2) {
                pages.push("...");
            }
        }

        for (let page = start; page <= end; page++) {
            pages.push(page);
        }

        if (end < totalPages) {
            if (end < totalPages - 1) {
                pages.push("...");
            }

            pages.push(totalPages);
        }

        return pages;
    };

    const hasChanges = initialProductData !== null &&
    JSON.stringify(productData) !== JSON.stringify(initialProductData);
    return <>

        {notification && (
            <Notification 
                message={notification.message} 
                errors={notification.errors}
                type={notification.type} 
                onClose={() => setNotification(null)}/>
        )}

        <FormModal
            isOpen={modalMode !== null}
            title={{
                create: "Додавання товару",
                edit: "Редагування товару",
                view: "Інформація про товар",
                delete: "Видалення товару"
            }[modalMode]}
            description={{
                create: "Вкажіть деталі про товар",
                edit: "Оновіть інформацію про товар",
                view: `Огляд товарної позиції ${productData.sku}`,
                delete: `Ви дійсно бажаєте видалити товар ${productData.sku}?`
            }[modalMode]}
            showSubmit={modalMode !== "view"}
            submitText={modalMode === "delete" ? "Видалити" : "Зберегти"}
            isSubmitDisabled={
                modalMode !== "delete" &&
                modalMode !== "view" &&
                !isFormValid
            }
            onSubmit={
                modalMode === "create"
                    ? handleCreateProduct
                    : modalMode === "edit"
                        ? () => handleEditProduct(selectedProductId)
                        : modalMode === "delete"
                            ? () => handleDeleteProduct(selectedProductId)
                            : undefined
            }
            onClose={() => {
                if (modalMode === "view" || modalMode === "delete") {
                    setModalMode(null);
                } else if (hasChanges) {
                    setShowConfirmModal(true);
                } else {
                    setModalMode(null);
                }
            }}
        >
            {(modalMode === "create" || modalMode === "edit") && (
                <ProductForm
                    productData={productData}
                    setProductData={setProductData}
                    categories={categories}
                    measures={measures}
                    isEdit={modalMode === "edit"}
                    isCreate={modalMode === "create"}
                />
            )}

            {modalMode === "view" && (
                <ProductDetails productData={productData} />
            )}

            {modalMode === "delete" && (
                <p>
                    Цю дію неможливо буде скасувати.
                </p>
            )}
        </FormModal>

        <ConfirmModal 
            isOpen={showConfirmModal}
            title="Скасування змін"
            description="Усі зміни, що були внесені до цієї форми не зберігаються. Чи бажаєте продовжити?"
            onSubmit={() => {
                    setProductData(ProductMapper.toFormData());
                    setInitialProductData(null);
                    setModalMode(null);
                    setSelectedProductId(null);
                    setShowConfirmModal(false);
            }}
            onClose={() => setShowConfirmModal(false)}>
        </ConfirmModal>

        <Header/>
            <div className="p-12 flex flex-col flex-wrap gap-12">
                <div className="flex flex-row justify-between">
                    <div className="flex flex-col">
                        <h2 className="text-xl font-bold">Товари</h2>
                        <p>Облік товарних позицій підприємства</p>
                    </div>
                    <div className="flex flex-row flex-wrap gap-4">
                        <button type="button" onClick={handleOpenCreateModal} className="btn btn-primary">Додати товар</button>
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
                        <input type="search" 
                                onChange={(e) => {
                                    setSearchValue(e.target.value);
                                    setCurrentPage(1);
                                }} 
                                required 
                                placeholder="Пошук" 
                        />
                        </label>
                    </div>
                    <Table
                        cols={cols}
                        rows={currentRows}
                        onEdit={handleOpenEditModal}
                        onView={handleOpenViewModal}
                        onDelete={handleOpenDeleteModal}
                    />

                    <div className="flex flex-col justify-center items-center gap-2 mt-6">
                        
                        <div className="flex justify-center items-center gap-2 mt-6">
                        <button className="btn btn-sm"
                                disabled={currentPage === 1}
                                onClick={() => setCurrentPage(prev => prev - 1)}>
                                    Попередня
                        </button>

                        {getVisiblePages().map((page, index) => (
                            page === "..." ? (
                                <span key={`dots-${index}`} className="px-2">
                                    ...
                                </span>
                            ) : (
                                <button
                                    key={page}
                                    className={`btn btn-sm ${
                                        currentPage === page
                                            ? "btn-primary"
                                            : "btn-outline"
                                    }`}
                                    onClick={() => setCurrentPage(page)}
                                >
                                    {page}
                                </button>
                            )
                        ))}
                        
                        <button className="btn btn-sm"
                                disabled={currentPage === totalPages || totalPages === 0}
                                onClick={() => setCurrentPage(prev => prev + 1)}>
                                    Наступна
                        </button>
                        </div>

                        <p className="text-sm text-gray-500 mt-2">
                            Показано {filteredRows.length === 0 ? 0 : startIndex + 1}–
                            {Math.min(startIndex + itemsPerPage, filteredRows.length)}
                            {" "}з {filteredRows.length} товарів
                        </p>

                    </div>
                </div>
            </div>
    </>
} 