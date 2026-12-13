
/**
 * Форма для створення контрагента
 * @param counterpartyData - дані контрагента з форми
 * @param setCounterpartyData - функція встановлення даних контрагента
 */
export default function CounterpartyForm({
    counterpartyData,
    setCounterpartyData
}) {
    const updateField = (field, value) => {
        setCounterpartyData(data => ({
            ...data,
            [field]: value
        }));
    };

    return (
        <div className="flex flex-col gap-6">
            <section>
                <h2 className="font-semibold mb-3">
                    Інформація про контрагента
                </h2>

                <div className="grid grid-cols-2 gap-4">
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Ім'я</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.firstName}
                            placeholder="Ім'я"
                            onChange={e => updateField("firstName", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ']+"
                            max={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Прізвище</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.surname}
                            placeholder="Прізвище"
                            onChange={e => updateField("surname", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ']+"
                            max={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset col-span-2">
                        <legend className="fieldset-legend">Назва компанії</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.companyName}
                            placeholder="Назва компанії"
                            onChange={e => updateField("companyName", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ.' \-]+"
                            maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Номер телефону</legend>
                        <input
                            required
                            type="tel"
                            className="input input-bordered w-full"
                            value={counterpartyData.phoneNumber}
                            placeholder="+380..."
                            onChange={e => updateField("phoneNumber", e.target.value)}
                            maxLength={13}
                        />
                        <p className="label">Дозволяється формат +380ХХХХХХХХХ</p>
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Електронна пошта</legend>
                        <input
                            type="email"
                            required
                            className="input input-bordered w-full"
                            value={counterpartyData.emailAddress}
                            placeholder="example@email.com"
                            onChange={e => updateField("emailAddress", e.target.value)}
                            maxLength={60}
                        />
                    </fieldset>
                </div>
            </section>

            <section>
                <h2 className="font-semibold mb-3">
                    Адреса контрагента
                </h2>

                <div className="grid grid-cols-2 gap-4">
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Місто</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.city}
                            required
                            placeholder="Місто"
                            onChange={e => updateField("city", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ' \-]+"
                            maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Область / регіон</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.region}
                            required
                            placeholder="Область"
                            onChange={e => updateField("region", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ' \-]+"
                            maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Район</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.district}
                            required
                            placeholder="Район"
                            onChange={e => updateField("district", e.target.value)}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ' \-]+"
                            maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Поштовий індекс</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.postalCode}
                            required
                            placeholder="Поштовий індекс"
                            onChange={e => updateField("postalCode", e.target.value)}
                            pattern="[0-9]{5}"
                            maxLength={5}
                        />
                    </fieldset>

                    <fieldset className="fieldset col-span-2">
                        <legend className="fieldset-legend">Вулиця, будинок</legend>
                        <input
                            className="input input-bordered w-full"
                            value={counterpartyData.streetAddress}
                            required
                            placeholder="Вулиця, номер будинку"
                            onChange={e => updateField("streetAddress", e.target.value)}
                            maxLength={100}
                            pattern="[A-Za-zА-Яа-яІіЇїЄҐґ0-9., ']+"
                        />
                    </fieldset>
                </div>
            </section>
        </div>
    );
}
