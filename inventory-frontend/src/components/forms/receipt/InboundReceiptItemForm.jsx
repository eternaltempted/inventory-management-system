import { useEffect, useState } from "react";
import ProductService from "../../../services/catalog/ProductService";
import VatRateService from "../../../services/VatRateService";


/**
 * Форма для заповнення деталей про товарні позиції конкретної прибуткової накладної
 * @param itemData - дані товарної позиції з форми
 * @param setItemData - функція для оновлення даних товарної позиції у формі
 * @param receiptItems - список товарних позицій накладної
 * @param setNotification - функція відображення сповіщень
 */
export default function InboundReceiptItemForm({
    itemData,
    setItemData,
    receiptItems = [],
    setNotification
}) {
    const [products, setProducts] = useState([]);
    const [rates, setRates] = useState([]);
    const [search, setSearch] = useState("");

    const selectedProduct = products.find(
        (product) =>
            `${product.name} - ${product.sku}` === search
    );

    const quantity = Number(itemData.qtyAccepted || 0);
    const price = Number(selectedProduct?.unitPrice || 0);
    const vat = Number(itemData.vatPercentage || 0);

    const withoutVat = price * quantity;
    const withVat = withoutVat * (1 + vat / 100);

    const deviation =
        Number(itemData.qtyAccepted || 0) -
        Number(itemData.qtyDelivered || 0);

    useEffect(() => {
        async function loadProducts() {
            try {
                const data = await ProductService.getProducts();
                setProducts(data);
            } catch (error) {
                setNotification({
                    type: "error",
                    message: error.message
                });
            }
        }

        loadProducts();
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

    return (
        <div className="grid grid-cols-1 lg:grid-cols-[minmax(0,0.9fr)_minmax(0,1.1fr)] gap-6">

            <div className="min-w-0 flex flex-col gap-3">

                <div className="flex flex-col gap-1">
                    <legend className="fieldset-legend">
                        Товар
                    </legend>

                    <datalist id="suggestions">
                        {products.map((product) => (
                            <option
                                key={product.id}
                                value={`${product.name} - ${product.sku}`}
                            />
                        ))}
                    </datalist>

                    <input
                        type="text"
                        className="input input-bordered w-full"
                        placeholder="Введіть назву товару"
                        autoComplete="on"
                        value={search}
                        onChange={(e) => {
                            const value = e.target.value;
                            setSearch(value);

                            const product = products.find(
                                p => `${p.name} - ${p.sku}` === value
                            );

                            setItemData(prev => ({
                                ...prev,
                                productId: product ? product.id : ""
                            }));
                        }}
                        list="suggestions"
                        maxLength={60}
                    />

                    <p className="label text-sm">
                        Товар повинен бути зареєстрований в системі
                    </p>
                </div>

                {selectedProduct && (
                    <>
                        <div className="card bg-base-200 border border-base-300">
                            <div className="card-body p-4 gap-1">
                                <h2 className="card-title text-base">
                                    Обраний товар
                                </h2>
                                <p>Товар: {selectedProduct.name}</p>
                                <p>Код: {selectedProduct.sku}</p>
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
                                    required
                                    placeholder="BATCH-001"
                                    className="input input-bordered w-full"
                                    onChange={(e) =>
                                        setItemData(prev => ({
                                            ...prev,
                                            batchNumber: e.target.value
                                        }))
                                    }
                                    maxLength={10}
                                />
                            </fieldset>

                            <fieldset>
                                <legend className="fieldset-legend">
                                    Прийнята кількість
                                </legend>
                                <input
                                    type="text"
                                    inputMode="numeric"
                                    placeholder="0"
                                    required
                                    value={itemData.qtyAccepted}
                                    onChange={(e) => {
                                        const value = e.target.value
                                            .replace(/[^0-9]/g, "")
                                            .slice(0, 6);

                                        setItemData(prev => ({
                                            ...prev,
                                            qtyAccepted: value
                                        }));
                                    }}
                                    className="input input-bordered w-full"
                                />
                            </fieldset>

                            <fieldset className="min-w-0">
                                <legend className="fieldset-legend">
                                    Термін придатності
                                </legend>
                                <input
                                    type="date"
                                    value={itemData.expiryDate}
                                    onChange={(e) =>
                                        setItemData(prev => ({
                                            ...prev,
                                            expiryDate: e.target.value
                                        }))
                                    }
                                    className="input input-bordered w-full"
                                />
                                <p className="label whitespace-normal text-sm">
                                    Якщо не контролюється - пропустіть
                                </p>
                            </fieldset>

                            <fieldset>
                                <legend className="fieldset-legend">
                                    Доставлена кількість
                                </legend>
                                <input
                                    type="text"
                                    inputMode="numeric"
                                    placeholder="0"
                                    required
                                    value={itemData.qtyDelivered}
                                    onChange={(e) => {
                                        const value = e.target.value
                                            .replace(/[^0-9]/g, "")
                                            .slice(0, 6);

                                        setItemData(prev => ({
                                            ...prev,
                                            qtyDelivered: value
                                        }));
                                    }}
                                    className="input input-bordered w-full"
                                />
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

                            <fieldset>
                                <legend className="fieldset-legend">
                                    Причина відхилення
                                </legend>
                                <input
                                    type="text"
                                    value={itemData.reasonOfDeviation}
                                    disabled={deviation >= 0}
                                    required={deviation < 0}
                                    placeholder="Причина"
                                    onChange={(e) =>
                                        setItemData(prev => ({
                                            ...prev,
                                            reasonOfDeviation: e.target.value
                                        }))
                                    }
                                    className="input input-bordered w-full"
                                    maxLength={30}
                                />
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

                                    <div className="min-w-0">
                                        <p className="text-xs text-base-content/60">
                                            Відхилення
                                        </p>
                                        <p className="font-semibold text-sm">
                                            {deviation}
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
                                                {item.qtyAccepted}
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
