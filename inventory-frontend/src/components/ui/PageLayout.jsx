import Pagination from "./Pagination";
import Table from "./Table";
import TableSkeleton from "./TableSkeleton";

/**
 * Шаблон сторінки для обліку з пагінацією та таблицею.
 * @param title - назва сторінки
 * @param description - опис сторінки
 * @param buttons - назви кнопок сторінки (наприклад, кнопка створення)
 * @param displayButtons - відображення кнопок в таблиці (за замовучуванням - false)
 * @param onAction - обробник дій користувача у разі натиснення на кнопку
 * @param tableState - стан таблиці (її рядки, параметри пошуку та пагінація)
 * @param setTableState - керування станом таблиці (зміна кількості відображених рядків, пошуковий запит тощо)
 * @param cols - стовпці таблиці, що використовуються у внутрішньому компоненті Table
 * @param rows - рядки таблиці, що використовуються у внутрішньому компоненті Table
 */
export default function PageLayout({
    title,
    description,
    buttons = {
        create: ""
    },
    displayButtons = {
        view: false,
        edit: false,
        post: false,
        delete: false,
        registerItem: false,
        assign: false
    },
    onAction = {
        create: () => {},
        edit: () => {},
        view: () => {},
        post: () => {},
        delete: () => {},
        registerItem: () => {},
        assign: () => {}
    },
    tableState,
    setTableState,
    cols,
    rows,
    loading = false
}) {
    
    return (<>
    <div className="p-12 flex flex-col flex-wrap gap-12">
        <div className="flex flex-row justify-between">
          <div className="flex flex-col">
            <h2 className="text-xl font-bold">{title}</h2>
            <p>{description}</p>
          </div>

          <div className="flex flex-row flex-wrap gap-4 items-center">
            {buttons.create && (<button
              type="button"
              onClick={onAction.create}
              className="btn btn-primary"
            >
              {buttons.create}
            </button>)}
          </div>
        </div>

        <div className="py-4 bg-white rounded-sm px-8 border-solid border border-gray-300">
          <div className="flex flex-row gap-4 py-4">
            <label className="input">
              <svg
                className="h-[1em] opacity-50"
                xmlns="http://www.w3.org/2000/svg"
                viewBox="0 0 24 24"
              >
                <g
                  strokeLinejoin="round"
                  strokeLinecap="round"
                  strokeWidth="2.5"
                  fill="none"
                  stroke="currentColor"
                >
                  <circle cx="11" cy="11" r="8"></circle>
                  <path d="m21 21-4.3-4.3"></path>
                </g>
              </svg>

              <input
                onChange={(e) =>
                  setTableState((prev) => ({
                    ...prev,
                    search: e.target.value,
                    currentPage: 0,
                  }))
                }
                type="search"
                placeholder="Пошук"
              />
            </label>
          </div>

          {loading ? (
            <TableSkeleton cols={cols.length} rows={{
              length: tableState.itemsPerPage,
              actionsLength: Object.values(displayButtons)
                                    .filter(Boolean)
                                    .length
            }}/>
          ) : (<Table
            cols={cols}
            rows={rows}
            search={tableState.search}
            actions={{
                onEdit: onAction.edit,
                onView: onAction.view,
                onDelete: onAction.delete,
                onItemAdd: onAction.registerItem,
                onPost: onAction.post,
                onAssign: onAction.assign,
            }}
            showButtons={displayButtons}
          />)}

          <Pagination tableState={tableState} 
                      setTableState={setTableState}
                      loading={loading} />
        </div>
      </div>
    </>)
}