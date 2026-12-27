import { useEffect, useState } from "react"
import StockService from "../../services/stock/StockService";

export default function InventoryProductSelect({
    value,
    onChange
}) {

    const [loading, setLoading] = useState(false);
    const [search, setSearch] = useState("");
    const [isOpen, setIsOpen] = useState(false);
    const [results, setResults] = useState([]);

    const handleSelect = inventoryProduct => {
        setSearch("");
        setIsOpen(false);
        onChange(inventoryProduct);
    }

    const handleSearchChange = e => {
        const value = e.target.value;

        setSearch(value);
        setResults([]);
        onChange(null);
    }

    useEffect(() => {
        if (search.trim().length < 2) {
            return;
        }

        const timeout = setTimeout(async () => {
            try {
                setLoading(true);

                const response = await StockService.getInventory(
                    0, 10, search
                );

                setResults(response.content);
            } catch {
                setResults([]);
            } finally {
                setLoading(false);
            }
        }, 400);

        return () => clearTimeout(timeout);
    }, [search]);

    const getInfo = inventoryProduct => {
        return `${inventoryProduct.productName} (${inventoryProduct.productSku})`
    }

    return <>
        <div className="relative w-full">
            <input type="text"
                className="input input-bordered w-full"
                placeholder="Пошук товару"
                value={isOpen ? search : value ? getInfo(value) : ""}
                onFocus={() => setIsOpen(true)}
                onChange={handleSearchChange} />

        {isOpen && (
            <ul className="absolute z-50 mt-1 w-full rounded-box border border-base-300 bg-base-100 shadow-lg">
                {loading && (
                    <li className="p-3 text-sm">Завантаження...</li>
                )}

                {!loading && results.length === 0 && search.trim().length >= 2 && (
                    <li className="p-3 text-sm">Товарів не знайдено</li>
                )}

                {results.map(inventoryProduct => (
                  <li key={inventoryProduct.batchId}>
                    <button type="button" 
                        className="w-full px-3 py-2 text-left hover:bg-base-200"
                        onClick={() => handleSelect(inventoryProduct)}>
                            {getInfo(inventoryProduct)}
                    </button>
                  </li>  
                ))}
            </ul>
        )}
        </div>
    </>
}