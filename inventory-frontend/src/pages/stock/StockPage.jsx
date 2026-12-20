import { useEffect, useState } from "react";
import StockService from "../../services/stock/StockService";
import StockMapper from "../../mappers/stock/StockMapper";
import Notification from "../../components/ui/Notification";
import PageLayout from "../../components/ui/PageLayout";

/**
 * Сторінка обліку інвентаризаційних записів та залишків підприємства
 */
export default function StockPage() {

    const cols = [
        "№ партії", "№ товару", 
        "Код товару", "Назва товару", 
        "Код партії", "Термін придатності", 
        "Кількість"
    ];

    const [tableState, setTableState] = useState({
        rows: [],
        search: "",
        currentPage: 1,
        itemsPerPage: 5,
    });

    const [notification, setNotification] = useState(null);

    useEffect(() => {
        async function loadInventory() {
            try {
                const inventory = await StockService.getInventory();
                const sorted = [...inventory].sort((a, b) => {
                    if (!a.expiryDate) return 1;
                    if (!b.expiryDate) return -1;
                    
                    return new Date(a.expiryDate) - new Date(b.expiryDate);
                });

                setTableState(prev => ({
                    ...prev,
                    rows: StockMapper.toTableRows(sorted, "inventory")
                }));

            } catch (error) {
                console.log(error);
                setNotification({
                    type: "error",
                    message: "Не вдалося завантажити інвентаризаційні записи."
                });
            }
        }

        loadInventory();
    }, []);

    const filteredRows = tableState.rows.filter((row) =>
        row.some((cell) =>
        String(cell ?? "")
            .toLowerCase()
            .includes(tableState.search.toLowerCase()),
        ),
    );

    const startIndex = (tableState.currentPage - 1) * tableState.itemsPerPage;

    const currentRows = filteredRows.slice(
        startIndex,
        startIndex + tableState.itemsPerPage,
    );

    return <>

        {notification && (
            <Notification 
                type={notification.type}
                message={notification.message}
                errors={notification.errors}
                onClose={() => setNotification(null)}
            />
        )}

        <PageLayout
            title={"Інвентаризаційні записи"}
            description={"Облік складських залишків підприємства"}
            buttons={{create: null}}
            cols={cols}
            rows={currentRows}
            tableState={tableState}
            setTableState={setTableState}
        />
    </>

}