const TableSkeleton = ({
    rows = {
        length: 5,
        actionsLength: 3
    },
    cols = 5
}) => {
    return (
        <div className="space-y-3 animate-pulse">
            {Array.from({length: rows.length}).map((_, rowIndex) => (
                <div key={rowIndex} className="flex gap-4">
                    {Array.from({length: cols}).map((_, colIndex) => (
                        <div key={colIndex} className="h-8 flex-1 bg-base-300 rounded"/>
                    ))}
                    
                    <div className="flex gap-2">
                        {Array.from({length: rows.actionsLength }).map((_, actionIndex) => (
                            <div key={actionIndex} className="h-8 w-8 bg-base-300 rounded"/>
                        ))}
                    </div>
                </div>
            ))}
        </div>
    )
}

export default TableSkeleton;