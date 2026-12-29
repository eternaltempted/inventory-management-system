
/**
 * Пагінація (розділення рядків таблиці з конкретним лімітом).
 * Використовується як окремий компонент для шаблону сторінки обліку.
 * @param tableState - стан таблиці (її рядки, конкретні значення для встановлення лімітів пагінації тощо)
 * @param setTableState - надання можливості керувати станом таблиці (змінювати параметри пошуку, сторінки, рядків)
 */
export default function Pagination({ tableState, setTableState, loading=false }) {
  const delta = 2;
  const pages = [];

  if (tableState.currentPage > delta + 1) {
    pages.push(1, "...");
  }

  for (
    let page = Math.max(1, tableState.currentPage - delta);
    page <= Math.min(tableState.totalPages, tableState.currentPage + delta);
    page++
  ) {
    pages.push(page);
  }

  if (tableState.currentPage < tableState.totalPages - delta) {
    pages.push("...", tableState.totalPages);
  }

  const changePage = (page) => {
    setTableState((prev) => ({
      ...prev,
      currentPage: page,
    }));
  };

  return <>
  {!loading && (
    <div className="flex flex-col justify-center items-center gap-2 mt-6">
      <div className="flex justify-center items-center gap-2">
        <button
          className="btn btn-sm"
          disabled={tableState.currentPage === 0}
          onClick={() => changePage(tableState.currentPage - 1)}
        >
          Попередня
        </button>

        {pages.map((page, index) =>
          page === "..." ? (
            <span key={`dots-${index}`} className="px-2">
              ...
            </span>
          ) : (
            <button
              key={page}
              className={`btn btn-sm ${
                tableState.currentPage === page - 1
                  ? "btn-primary"
                  : "btn-outline"
              }`}
              onClick={() => changePage(page - 1)}
            >
              {page}
            </button>
          )
        )}

        <button
          className="btn btn-sm"
          disabled={tableState.totalPages === 0 ||
          tableState.currentPage >= tableState.totalPages - 1}
          onClick={() => changePage(tableState.currentPage + 1)}
        >
          Наступна
        </button>
      </div>

      <p className="text-sm text-gray-500 mt-2">
        Показано {tableState.rows.length === 0 ? 0 : tableState.currentPage * tableState.itemsPerPage + 1}–
        {tableState.currentPage * tableState.itemsPerPage + tableState.rows.length}{" "}
        з {tableState.totalElements} рядків
      </p>
    </div>
  )}
  </>
}
