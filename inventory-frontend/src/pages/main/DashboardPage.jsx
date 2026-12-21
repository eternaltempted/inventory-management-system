import { useEffect, useState } from "react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";
import UserService from "../../services/user/UserService";
import StockService from "../../services/stock/StockService";
import InboundReceiptService from "../../services/receipt/InboundReceiptService";
import OutboundReceiptService from "../../services/receipt/OutboundReceiptService";
import Notification from "../../components/ui/Notification";

const DAY_MS = 24 * 60 * 60 * 1000;

/**
 * Розрахунок формул для формування звітності підприємства
 * @param stock - інвентаризаційні записи підприємства
 * @param inbound - прибуткові накладні підприємства
 * @param outbound - видаткові накладні підприємства
 * @returns Об'єкт з наступними розрахунками:
 * - загальна кількість товарів в інвентарі
 * - позицій у наявності r.qty > 0, де r - кількість товарів однієї партії в інвентарі)
 * - позиції, термін придатності яких закінчується за 30 діб
 * - позиції, термін придатності яких вже вибув
 * - кількість проведених прибуткових накладних через статус COMPLETED
 * - кількість проведених видаткових накладних через статус COMPLETED
 * - позиції, термін придатності яких скоро закінчується (до 5 позицій з найранішним терміном придатності)
 */
function calcDashboard(stock, inbound, outbound) {

    const T = new Date().getTime();
    const daysLeft = (r) => (new Date(r.expiryDate).getTime() - T) / DAY_MS;

    return {
        total: stock.reduce((sum, r) => sum + Number(r.qty), 0),
        inStock: stock.filter(r => Number(r.qty) > 0).length,
        expiringSoon: stock.filter(r => r.expiryDate && Number(r.qty) > 0 && daysLeft(r) >= 0 && daysLeft(r) <= 30).length,
        expired: stock.filter(r => r.expiryDate && Number(r.qty) > 0 && daysLeft(r) < 0).length,
        inboundDone: inbound.filter(r => r.currentStatus === "COMPLETED").length,
        outboundDone: outbound.filter(r => r.currentStatus === "COMPLETED").length,
        nearest: stock
            .filter(r => r.expiryDate)
            .filter(r => r.qty > 0)
            .sort((a, b) => new Date(a.expiryDate) - new Date(b.expiryDate))
            .slice(0, 5),
    };
}

/**
 * Сторінка з відображенням підсумкової інформації про залишки підприємства
 */
export default function DashboardPage() {
    const [user, setUser] = useState({});
    const [stock, setStock] = useState([]);
    const [inbound, setInbound] = useState([]);
    const [outbound, setOutbound] = useState([]);
    const [notification, setNotification] = useState(null);

    useEffect(() => {
        UserService.getCurrentUser().then(setUser).catch(_ => {
          setNotification({
            type: "error",
            message: "Не вдалося завантажити користувача."
          });
        });
        Promise.all([
            StockService.getInventory(),
            InboundReceiptService.getReceipts(),
            OutboundReceiptService.getReceipts(),
        ])
            .then(([s, i, o]) => { setStock(s); setInbound(i); setOutbound(o); })
            .catch(_ => {
              setNotification({
                type: "error",
                message: "Не вдалося завантажити інформацію про інвентар."
              })
            });
    }, []);

    const d = calcDashboard(stock, inbound, outbound);

    const byProduct = Object.values(
        stock
        .filter(r => r.qty > 0)
        .reduce((acc, r) => {
            acc[r.productSku] ??= { name: r.productName, qty: 0 };
            acc[r.productSku].qty += Number(r.qty);
            return acc;
        }, {})
    );

    const cards = [
        ["Загальний залишок", d.total],
        ["Позицій у наявності", d.inStock],
        ["Закінчуються за 30 днів", d.expiringSoon],
        ["Прострочені з залишком", d.expired],
        ["Прибуткових проведено", d.inboundDone],
        ["Видаткових проведено", d.outboundDone],
    ];


return (
  <>

  {notification && (
    <Notification
      type={notification.type}
      message={notification.message}
      errors={notification.errors}
      onClose={() => setNotification(null)}
    />
  )}

  <div className="min-h-screen bg-base-200/40 p-4 sm:p-6 lg:p-8">
    <div className="mx-auto max-w-7xl space-y-7">

      <header className="flex flex-col gap-1">
        <h1 className="text-2xl font-bold tracking-tight">
          Вітаю, {user.firstName || "користувачу"}!
        </h1>
        <p className="text-sm text-base-content/60">
          Огляд складського обліку та руху товарів
        </p>
      </header>

      <section>
        <h2 className="mb-3 text-sm font-semibold text-base-content/70">
          Загальна статистика
        </h2>

        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:grid-cols-3">
          {cards.map(([label, value]) => (
            <div
              key={label}
              className="rounded-xl border border-base-300 bg-base-100 p-5"
            >
              <p className="text-sm text-base-content/60">
                {label}
              </p>
              <p className="mt-2 text-3xl font-semibold tracking-tight">
                {value.toLocaleString("uk-UA")}
              </p>
            </div>
          ))}
        </div>
      </section>

      <section className="rounded-xl border border-base-300 bg-base-100 p-4 sm:p-6">
        <div className="mb-5">
          <h2 className="font-semibold">
            Залишки за товарами
          </h2>
          <p className="mt-1 text-sm text-base-content/60">
            Кількість товарів на складі за найменуваннями
          </p>
        </div>

        <div className="h-72 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart
              data={byProduct}
              margin={{ top: 10, right: 10, left: 0, bottom: 5 }}
            >
              <XAxis
                dataKey="name"
                tick={{ fontSize: 11 }}
                axisLine={false}
                tickLine={false}
              />
              <YAxis
                tick={{ fontSize: 11 }}
                axisLine={false}
                tickLine={false}
              />
              <Tooltip
                cursor={{ fill: "currentColor", opacity: 0.05 }}
                contentStyle={{
                  borderRadius: "10px",
                  border: "1px solid var(--fallback-bc, #ccc)",
                }}
              />
              <Bar
                dataKey="qty"
                name="Залишок"
                fill="#0462d3"
                radius={[5, 5, 0, 0]}
                maxBarSize={48}
              />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </section>

      <section className="overflow-hidden rounded-xl border border-base-300 bg-base-100">
        <div className="flex flex-col gap-1 p-4 sm:p-5">
          <h2 className="font-semibold">
            Найближчі до закінчення партії
          </h2>
          <p className="text-sm text-base-content/60">
            Партії з найранішим терміном придатності
          </p>
        </div>

        {d.nearest.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="table table-zebra">
              <thead>
                <tr className="text-xs uppercase text-base-content/50">
                  <th>Товар</th>
                  <th>Номер партії</th>
                  <th>Термін придатності</th>
                  <th className="text-right">Залишок</th>
                </tr>
              </thead>
              <tbody>
                {d.nearest.map((r) => (
                  <tr key={r.batchId}>
                    <td className="font-medium">
                      {r.productName}
                    </td>
                    <td className="text-base-content/70">
                      {r.batchNumber}
                    </td>
                    <td>{r.expiryDate}</td>
                    <td className="text-right font-medium">
                      {r.qty}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="p-8 text-center text-sm text-base-content/50">
            Немає партій із зазначеним терміном придатності
          </div>
        )}
      </section>

    </div>
  </div>
  </>
);

}