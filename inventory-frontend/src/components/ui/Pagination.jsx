
/**
 * Пагінація (розділення рядків таблиці з конкретним лімітом).
 * Використовується як окремий компонент для шаблону сторінки обліку.
 * @param tableState - стан таблиці (її рядки, конкретні значення для встановлення лімітів пагінації тощо)
 * @param setTableState - надання можливості керувати станом таблиці (змінювати параметри пошуку, сторінки, рядків)
 */
export default function Pagination({ tableState, setTableState }) {
  const filteredRows = tableState.rows.filter((row) =>
    row.some((cell) =>
      String(cell ?? "")
        .toLowerCase()
        .includes(tableState.search.toLowerCase())
    )
  );

  const totalPages = Math.ceil(
    filteredRows.length / tableState.itemsPerPage
  );

  const currentPage = Math.min(
    tableState.currentPage,
    Math.max(totalPages, 1)
  );

  const delta = 2;
  const pages = [];

  if (currentPage > delta + 1) {
    pages.push(1, "...");
  }

  for (
    let page = Math.max(1, currentPage - delta);
    page <= Math.min(totalPages, currentPage + delta);
    page++
  ) {
    pages.push(page);
  }

  if (currentPage < totalPages - delta) {
    pages.push("...", totalPages);
  }

  const startIndex = (currentPage - 1) * tableState.itemsPerPage;

  const changePage = (page) => {
    setTableState((prev) => ({
      ...prev,
      currentPage: page,
    }));
  };

  return (
    <div className="flex flex-col justify-center items-center gap-2 mt-6">
      <div className="flex justify-center items-center gap-2">
        <button
          className="btn btn-sm"
          disabled={currentPage === 1}
          onClick={() => changePage(currentPage - 1)}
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
                currentPage === page ? "btn-primary" : "btn-outline"
              }`}
              onClick={() => changePage(page)}
            >
              {page}
            </button>
          )
        )}

        <button
          className="btn btn-sm"
          disabled={currentPage >= totalPages || totalPages === 0}
          onClick={() => changePage(currentPage + 1)}
        >
          Наступна
        </button>
      </div>

      <p className="text-sm text-gray-500 mt-2">
        Показано {filteredRows.length === 0 ? 0 : startIndex + 1}–
        {Math.min(startIndex + tableState.itemsPerPage, filteredRows.length)}{" "}
        з {filteredRows.length} рядків
      </p>
    </div>
  );
}
