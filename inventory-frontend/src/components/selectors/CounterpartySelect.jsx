import { useEffect, useState } from "react"
import CounterpartyService from "../../services/user/CounterpartyService";

export default function CounterpartySelect({
    onChange,
    value,
    isCompleted
}) {

    const [loading, setLoading] = useState(false);
    const [search, setSearch] = useState("");
    const [isOpen, setIsOpen] = useState(false);
    const [selected, setSelected] = useState(null);
    const [results, setResults] = useState([]);

    const getInitialCounterparty = id => {
        if (!id) return Promise.resolve(null);

        return CounterpartyService.getCounterparty(id)
        .then(data => {
            return {
                id: data?.id,
                firstName: data?.firstName,
                surname: data?.surname,
                companyName: data?.companyName,
            }
        });
    }

    useEffect(() => {
        if (!value) {
            return;
        }

        getInitialCounterparty(value).then(setSelected);
    }, [value]);

    const getName = counterparty => {
        return counterparty.companyName 
            ? counterparty.companyName 
            : `${counterparty.firstName} ${counterparty.surname}`;
    }

    const handleSelect = counterparty => {
        setSelected(counterparty);
        setSearch("");
        setIsOpen(false);
        onChange(counterparty.id);
    }

    useEffect(() => {
        if (search.trim().length < 2) {
            return;
        }

        const timeout = setTimeout(async () => {
            try {
                setLoading(true);

                const response = await CounterpartyService.getAll(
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

    return <>
        <div className="relative w-full">
            <input type="text"
                className="input input-bordered w-full"
                placeholder="Пошук контрагента"
                value={isOpen ? search : selected ? getName(selected) : ""}
                disabled={isCompleted}
                onFocus={() => setIsOpen(true)}
                onChange={e => setSearch(e.target.value)} />

        {isOpen && (
            <ul className="absolute z-50 mt-1 w-full rounded-box border border-base-300 bg-base-100 shadow-lg">
                {loading && (
                    <li className="p-3 text-sm">Завантаження...</li>
                )}

                {!loading && results.length === 0 && search.trim().length >= 2 && (
                    <li className="p-3 text-sm">Контрагентів не знайдено</li>
                )}

                {results.map(counterparty => (
                  <li key={counterparty.id}>
                    <button type="button" 
                        className="w-full px-3 py-2 text-left hover:bg-base-200"
                        onClick={() => handleSelect(counterparty)}>
                            {getName(counterparty)}
                    </button>
                  </li>  
                ))}
            </ul>
        )}
        </div>
    </>
}