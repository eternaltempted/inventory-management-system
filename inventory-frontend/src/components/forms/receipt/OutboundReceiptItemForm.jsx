import { useEffect, useState } from "react";
import VatRateService from "../../../services/VatRateService";
import StockService from "../../../services/inventory/StockService";
import ProductService from "../../../services/catalog/ProductService";

/**
 * Форма для заповнення деталей про товарні позиції конкретної видаткової накладної
 * @param itemData - дані товарної позиції з форми
 * @param setItemData - функція для оновлення даних товарної позиції у формі
 * @param receiptItems - список товарних позицій накладної
 * @param setNotification - функція відображення сповіщень
 */
export default function OutboundReceiptItemForm({
    itemData,
    setItemData,
    receiptItems = [],
    setNotification
}) {
    const [inventoryProducts, setInventoryProducts] = useState([]);
    const [products, setProducts] = useState([]);
    const [rates, setRates] = useState([]);

    const [search, setSearch] = useState("");

    const selectedInventoryProduct = inventoryProducts.find(
    item => item.batchId === Number(itemData.batchId)
    );

    const selectedProduct = products.find(
    product => product.id === selectedInventoryProduct?.productId
    );

    const price = Number(selectedProduct?.unitPrice || 0);
    const qty = Number(itemData.qty || 0);
    const vat = Number(itemData.vatPercentage || 0);

    const withoutVat = price * qty;
    const withVat = withoutVat * (1 + vat / 100);

    useEffect(() => {
        async function loadInventory() {
            try {
                const data = await StockService.getInventory();
                setInventoryProducts(data);
            } catch (error) {
                setNotification({
                    type: "error",
                    message: error.message
                });
            }
        }

        loadInventory();
    }, [setNotification]);

    useEffect(() => {
        async function loadRates() {
            try {
                const data = await VatRateService.getRates();
                setRates(data);
            } catch (error) {
                setNotification({
                    type: "error",
                    message: error.message
                });
            }
        }

        loadRates();
    }, [setNotification]);

    useEffect(() => {
    async function loadProducts() {
        try {
        const data = await ProductService.getProducts();
        setProducts(data);
        } catch (error) {
        setNotification({
            type: "error",
            message: error.message,
        });
        }
    }

    loadProducts();
    }, [setNotification]);

    return (
        <div className="grid grid-cols-1 lg:grid-cols-[minmax(0,0.9fr)_minmax(0,1.1fr)] gap-6">

            <div className="min-w-0 flex flex-col gap-3">

                <div className="flex flex-col gap-1">
                    <legend className="fieldset-legend">
                        Товар
                    </legend>

                    <datalist id="suggestions">
                        {inventoryProducts.filter(product => Number(product.qty) > 0)
                        .map((product) => (
                            <option
                                key={product.batchId}
                                value={`${product.productName} - ${product.productSku}`}
                            />
                        ))}
                    </datalist>

                    <input
                    type="text"
                    className="input input-bordered w-full"
                    placeholder="Введіть назву товару"
                    value={search}
                    onChange={(e) => {
                        const value = e.target.value;
                        setSearch(value);

                        const selected = inventoryProducts.find(
                        item =>
                            `${item.productName} - ${item.productSku}` === value
                        );

                        setItemData(prev => ({
                        ...prev,
                        batchId: selected ? selected.batchId : "",
                        qty: "",
                        }));
                        
                    }}
                    list="suggestions"
                    maxLength={60}
                    />

                    <p className="label text-sm">
                        Товар повинен бути зареєстрований в системі
                    </p>
                </div>

                {selectedInventoryProduct && (
                    <>
                        <div className="card bg-base-200 border border-base-300">
                            <div className="card-body p-4 gap-1">
                                <h2 className="card-title text-base">
                                    Обраний товар
                                </h2>
                                <p>Товар: {selectedInventoryProduct.productName}</p>
                                <p>Код: {selectedInventoryProduct.productSku}</p>
                                <p>Термін придатності: {selectedInventoryProduct.expiryDate ?? "без строку"}</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-2 gap-3">

                            <fieldset>
                                <legend className="fieldset-legend">
                                    Номер партії
                                </legend>
                                <input
                                    type="text"
                                    value={itemData.batchNumber}
                                    disabled
                                    placeholder={
                                        selectedInventoryProduct.batchNumber
                                    }
                                    className="input input-bordered w-full"
                                    maxLength={10}
                                />
                            </fieldset>

                            <fieldset>
                                <legend className="fieldset-legend">Кількість</legend>
                                <input
                                    type="text"
                                    inputMode="numeric"
                                    placeholder="0"
                                    required
                                    maxLength={6}
                                    value={itemData.qty}
                                    onChange={(e) => {
                                    const value = e.target.value
                                        .replace(/[^0-9]/g, "")
                                        .slice(0, 6);

                                    if (Number(value) <= Number(selectedInventoryProduct?.qty)) {
                                        setItemData(prev => ({
                                        ...prev,
                                        qty: value,
                                        }));
                                    }
                                    }}
                                    className="input input-bordered w-full"
                                />
                                <p className="label text-sm">
                                    Доступно: {selectedInventoryProduct?.qty ?? 0}
                                </p>
                                </fieldset>

                            <fieldset className="min-w-0">
                                <legend className="fieldset-legend">
                                    Відсоток ПДВ
                                </legend>
                                <select
                                    value={itemData.vatPercentage}
                                    onChange={(e) =>
                                        setItemData(prev => ({
                                            ...prev,
                                            vatPercentage: e.target.value
                                        }))
                                    }
                                    className="select select-bordered w-full"
                                >
                                    <option value="" disabled>
                                        Оберіть ставку ПДВ
                                    </option>

                                    {rates.map((rate) => (
                                        <option key={rate} value={rate}>
                                            {rate}%
                                        </option>
                                    ))}
                                </select>
                            </fieldset>
                        </div>

                        <div className="card bg-base-200 border border-base-300">
                            <div className="card-body p-4 gap-3">
                                <h2 className="card-title text-base">
                                    Підсумкова інформація
                                </h2>

                                <div className="grid grid-cols-3 gap-2">
                                    <div className="min-w-0">
                                        <p className="text-xs text-base-content/60">
                                            Ціна за одиницю
                                        </p>
                                        <p className="font-semibold text-sm wrap-break-words">
                                            {price.toFixed(2)} грн.
                                        </p>
                                    </div>

                                    <div className="min-w-0">
                                        <p className="text-xs text-base-content/60">
                                            Сума без ПДВ
                                        </p>
                                        <p className="font-semibold text-sm wrap-break-words">
                                            {withoutVat.toFixed(2)} грн.
                                        </p>
                                    </div>

                                    <div className="min-w-0">
                                        <p className="text-xs text-base-content/60">
                                            Сума з ПДВ
                                        </p>
                                        <p className="font-semibold text-sm wrap-break-words">
                                            {withVat.toFixed(2)} грн.
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </>
                )}
            </div>

            <aside className="min-w-0 lg:border-l lg:border-base-300 lg:pl-5">

                <div className="flex items-center justify-between mb-4">
                    <h2 className="text-lg font-semibold">
                        Додані товари
                    </h2>

                    <span className="badge badge-primary rounded">
                        {receiptItems.length}
                    </span>
                </div>

                {receiptItems.length > 0 ? (
                    <div className="space-y-3 max-h-137.5 overflow-y-auto pr-1">

                        {receiptItems.map((item) => (
                            <div
                                key={item.batchId}
                                className="card bg-base-200 border border-base-300"
                            >
                                <div className="card-body p-4 gap-3">

                                    <div className="flex items-center justify-between">
                                        <span className="font-semibold">
                                            Партія №{item.batchId} ({item.batchNumber})
                                        </span>
                                        <span className="badge badge-ghost">
                                            ПДВ {item.vatPercentage}%
                                        </span>
                                    </div>

                                    <div className="grid grid-cols-2 gap-3">

                                        <div>
                                            <p className="text-xs text-base-content/60">
                                                Кількість
                                            </p>
                                            <p className="font-semibold">
                                                {item.qty}
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-xs text-base-content/60">
                                                Ціна за одиницю
                                            </p>
                                            <p className="font-semibold">
                                                {Number(item.unitPrice).toFixed(2)} грн.
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-xs text-base-content/60">
                                                Сума без ПДВ
                                            </p>
                                            <p className="font-semibold">
                                                {Number(item.priceWithoutVat).toFixed(2)} грн.
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-xs text-base-content/60">
                                                Сума з ПДВ
                                            </p>
                                            <p className="font-semibold">
                                                {Number(item.priceWithVat).toFixed(2)} грн.
                                            </p>
                                        </div>

                                    </div>
                                </div>
                            </div>
                        ))}

                    </div>
                ) : (
                    <div className="rounded-xl border border-dashed border-base-300 p-8 text-center">
                        <p className="text-sm text-base-content/60">
                            Товарні позиції ще не додані
                        </p>
                    </div>
                )}
            </aside>

        </div>
    );
}
