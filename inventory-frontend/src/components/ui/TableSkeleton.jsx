const TableSkeleton = ({
    rows = 5,
    cols = 5
}) => {
    return (
        <div className="space-y-3 animate-pulse">
            {Array.from({length: rows}).map((_, rowIndex) => (
                <div key={rowIndex} className="flex gap-4">
                    {Array.from({length: cols}).map((_, colIndex) => (
                        <div key={colIndex} className="h-8 flex-1 bg-base-300 rounded"/>
                    ))}
                </div>
            ))}
        </div>
    )
}

export default TableSkeleton;