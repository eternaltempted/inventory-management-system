/**
 * Компонент для створення таблиць для прибуткових та видаткових накладних
 */
export default function Table({ cols = [], rows = [] }) {
    return (
        <table className="table">
            <thead>
                <tr>
                    {cols.map((col, index) => (
                        <th key={index}>{col}</th>
                    ))}
                </tr>
            </thead>

            <tbody>
                {rows.map((row, rowIndex) => (
                    <tr key={rowIndex}>
                        {row.map((cell, cellIndex) => (
                            <td key={cellIndex}>
                                {cell ?? "-"}
                            </td>
                        ))}
                    </tr>
                ))}
            </tbody>
        </table>
    );
}