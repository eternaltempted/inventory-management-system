import {
    IconPencil,
    IconTrash,
    IconEye,
    IconSearch,
    IconPackageExport,
    IconTagPlus,
    IconTruckDeliveryPin
} from "@tabler/icons-react";

/**
 * Компонент таблиці для стандартних сторінок з обліком ТМЦ
 * @param cols - стовпці таблиці
 * @param rows - рядки таблиці
 * @param search - пошуковий запит
 * @param actions - обробник дій при натисненні на кнопку
 * @param showButtons - відображення кнопок таблиці залежно від сторінки
 */
export default function Table({
    cols = [],
    rows = [],
    search,
    actions = {
        onView: () => {},
        onEdit: () => {},
        onDelete: () => {},
        onPost: () => {},
        onAssign: () => {},
        onItemAdd: () => {}
    },
    showButtons = {}
}) {

    const shouldDisplay = (btn, item) => typeof btn === "function" ? btn(item) : btn;

    return (<>
    <table className="table">
            <thead>
                <tr>
                    {cols.map((col, index) => (
                        <th key={index}>{col}</th>
                    ))}
                    {Object.values(showButtons).some(Boolean) && (
                        <th className="text-right">Дії</th>
                    )}
                </tr>
            </thead>

            <tbody>
                {rows.length === 0 && search?.trim() ? (
                    <tr>
                        <td
                            colSpan={cols.length + 1}
                            className="h-20 p-0"
                        >
                            <div className="flex h-40 flex-col items-center justify-center gap-2 text-base-content/50">
                                <IconSearch
                                    size={28}
                                    stroke={1.5}
                                    className="opacity-50"
                                />

                                <span className="font-medium">
                                    
                                    Результатів не знайдено
                                </span>
                            </div>
                        </td>
                    </tr>
                ) : (
                    rows.map((row, rowIndex) => (
                        <tr key={rowIndex}>
                            {row.map((cell, cellIndex) => (
                                <td className="max-w-40 truncate" key={cellIndex}>
                                    {cell ?? "—"}
                                </td>
                            ))}

                            <td>
                                <div className="flex justify-end gap-0.5">

                                    {shouldDisplay(showButtons.assign, row) && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost text-[#9a4999] btn-sm px-1"
                                            title="Призначити кур'єра на доставку"
                                            onClick={() => actions.onAssign?.(row[0])}
                                        >
                                            <IconTruckDeliveryPin size={18} stroke={1.8} />
                                        </button>
                                    )}

                                    {shouldDisplay(showButtons.post, row) && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost text-[#4b9a49] btn-sm px-1"
                                            title="Провести"
                                            onClick={() => actions.onPost?.(row[0])}
                                        >
                                            <IconPackageExport size={18} stroke={1.8} />
                                        </button>
                                    )}

                                    {shouldDisplay(showButtons.registerItem, row) && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost text-[#316ebe] btn-sm px-1"
                                            title="Зареєструвати товари"
                                            onClick={() => actions.onItemAdd?.(row[0])}
                                        >
                                            <IconTagPlus size={18} stroke={1.8} />
                                        </button>
                                    )}
                                    
                                    {shouldDisplay(showButtons.view, row) && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm px-1"
                                        title="Переглянути"
                                        onClick={() => actions.onView?.(row[0])}
                                    >
                                        <IconEye size={18} stroke={1.8} />
                                    </button>
                                    )}

                                    {shouldDisplay(showButtons.edit, row) && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm px-1"
                                        title="Редагувати"
                                        onClick={() => actions.onEdit?.(row[0])}
                                    >
                                        <IconPencil size={18} stroke={1.8} />
                                    </button>
                                    )}

                                    {shouldDisplay(showButtons.delete, row) && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm text-error px-1"
                                        title="Видалити"
                                        onClick={() => actions.onDelete?.(row[0])}
                                    >
                                        <IconTrash size={18} stroke={1.8} />
                                    </button>
                                    )}
                                </div>
                            </td>
                        </tr>
                    ))
                )}
            </tbody>
        </table>
    </>
        
    );
}