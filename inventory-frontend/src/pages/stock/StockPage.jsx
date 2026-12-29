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
        "Кількість", "Ціна за одиницю"
    ];

    const [tableState, setTableState] = useState({
        rows: [],
        search: "",
        currentPage: 0,
        itemsPerPage: 10,
        totalPages: 0,
        totalElements: 0
    });

    const [notification, setNotification] = useState(null);
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        async function loadInventory() {
            
            setLoading(true);
            
            try {
                const request = await StockService.getInventory(
                    tableState.currentPage,
                    tableState.itemsPerPage,
                    tableState.search
                );

                setTableState(prev => ({
                    ...prev,
                    rows: StockMapper.toTableRows(request.content),
                    totalPages: request.page.totalPages,
                    totalElements: request.page.totalElements
                }));

            } catch {
                setNotification({
                    type: "error",
                    message: "Не вдалося завантажити інвентаризаційні записи."
                });
            } finally {
                setLoading(false);
            }
        }

        loadInventory();
    }, [tableState.currentPage,
        tableState.itemsPerPage,
        tableState.search
    ]);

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
            rows={tableState.rows}
            tableState={tableState}
            setTableState={setTableState}
            loading={loading}
        />
    </>

}