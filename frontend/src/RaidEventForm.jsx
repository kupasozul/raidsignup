import { useState } from "react";

function RaidEventForm({ raid, onSave, onCancel, saving }) {
    const [form, setForm] = useState(() => raid ? {
        title: raid.title,
        raidDate: raid.raidDate.slice(0, 16),
        difficulty: raid.difficulty,
        maxTanks: raid.maxTanks,
        maxHealers: raid.maxHealers,
        maxDps: raid.maxDps
    } : {
        title: "",
        raidDate: "",
        difficulty: "",
        maxTanks: 0,
        maxHealers: 0,
        maxDps: 0
    });

    function updateField(event) {
        const { name, value } = event.target;
        setForm((current) => ({ ...current, [name]: value }));
    }

    function submit(event) {
        event.preventDefault();
        onSave({
            ...form,
            maxTanks: Number(form.maxTanks),
            maxHealers: Number(form.maxHealers),
            maxDps: Number(form.maxDps)
        });
    }

    return (
        <form className="admin-form" onSubmit={submit}>
            <h2>{raid ? "Raid szerkesztése" : "Új raid"}</h2>

            <label>
                Cím
                <input name="title" value={form.title} onChange={updateField} required />
            </label>

            <label>
                Dátum és idő
                <input
                    name="raidDate"
                    type="datetime-local"
                    value={form.raidDate}
                    onChange={updateField}
                    required
                />
            </label>

            <label>
                Nehézség
                <input
                    name="difficulty"
                    value={form.difficulty}
                    onChange={updateField}
                    required
                />
            </label>

            <label>
                Tank férőhely
                <input
                    name="maxTanks"
                    type="number"
                    min="0"
                    step="1"
                    value={form.maxTanks}
                    onChange={updateField}
                    required
                />
            </label>

            <label>
                Healer férőhely
                <input
                    name="maxHealers"
                    type="number"
                    min="0"
                    step="1"
                    value={form.maxHealers}
                    onChange={updateField}
                    required
                />
            </label>

            <label>
                DPS férőhely
                <input
                    name="maxDps"
                    type="number"
                    min="0"
                    step="1"
                    value={form.maxDps}
                    onChange={updateField}
                    required
                />
            </label>

            <div className="raid-actions">
                <button type="submit" disabled={saving}>
                    {saving ? "Mentés…" : "Mentés"}
                </button>
                <button type="button" className="secondary" onClick={onCancel}>
                    Mégse
                </button>
            </div>
        </form>
    );
}

export default RaidEventForm;