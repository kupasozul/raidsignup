import { useEffect, useState } from "react";
import { api } from "./api.js";
import RaidEventForm from "./RaidEventForm.jsx";

function RaidBoard({ session, onLogout }) {
    const [raids, setRaids] = useState([]);
    const [signupsByRaid, setSignupsByRaid] = useState({});
    const [openRaidId, setOpenRaidId] = useState(null);
    const [formRaidId, setFormRaidId] = useState(null);
    const [loadingRaidId, setLoadingRaidId] = useState(null);
    const [form, setForm] = useState({
        characterName: "",
        characterClass: "",
        combatRole: "DPS"
    });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [raidForm, setRaidForm] = useState(null);
    const [savingRaid, setSavingRaid] = useState(false);
    const isAdmin = session.roles.includes("ROLE_ADMIN");

    useEffect(() => {
        let active = true;

        api("/api/raids")
            .then((data) => {
                if (active) {
                    setRaids(data);
                }
            })
            .catch((requestError) => {
                if (active) {
                    setError(requestError.message);
                }
            })
            .finally(() => {
                if (active) {
                    setLoading(false);
                }
            });

        return () => {
            active = false;
        };
    }, []);

    async function toggleRoster(raidId) {
        if (openRaidId === raidId) {
            setOpenRaidId(null);
            return;
        }

        setOpenRaidId(raidId);

        if (Object.prototype.hasOwnProperty.call(signupsByRaid, raidId)) {
            return;
        }

        await loadSignups(raidId);
    }

    async function loadSignups(raidId) {
        setLoadingRaidId(raidId);
        setError("");

        try {
            const signups = await api(`/api/raids/${raidId}/signups`);
            setSignupsByRaid((current) => ({ ...current, [raidId]: signups }));
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setLoadingRaidId(null);
        }
    }

    async function submitSignup(event, raidId) {
        event.preventDefault();
        setError("");

        try {
            const signup = await api(`/api/raids/${raidId}/signups`, {
                method: "POST",
                body: JSON.stringify(form)
            });

            setSignupsByRaid((current) => ({
                ...current,
                [raidId]: [...(current[raidId] ?? []), signup]
            }));
            setOpenRaidId(raidId);
            setFormRaidId(null);
            setForm({
                characterName: "",
                characterClass: "",
                combatRole: "DPS"
            });
        } catch (requestError) {
            setError(requestError.message);
        }
    }

    async function mutateSignup(raidId, signupId, method, status) {
        setLoadingRaidId(raidId);
        setError("");

        try {
            const statusPath = method === "PUT" ? "/status" : "";
            const options = method === "PUT"
                ? { method, body: JSON.stringify({ status }) }
                : { method };

            await api(`/api/raids/${raidId}/signups/${signupId}${statusPath}`, options);
            const signups = await api(`/api/raids/${raidId}/signups`);
            setSignupsByRaid((current) => ({ ...current, [raidId]: signups }));
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setLoadingRaidId(null);
        }
    }

    async function saveRaid(data) {
        setError("");
        setSavingRaid(true);

        try {
            const raid = raidForm.raid;
            const path = raid ? `/api/raids/${raid.id}` : "/api/raids";
            const method = raid ? "PUT" : "POST";

            await api(path, {
                method,
                body: JSON.stringify(data)
            });

            setRaids(await api("/api/raids"));
            setRaidForm(null);
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setSavingRaid(false);
        }
    }

    async function deleteRaid(raid) {
        if (!window.confirm(`Biztosan törlöd ezt a raidet: ${raid.title}?`)) {
            return;
        }

        setError("");

        try {
            await api(`/api/raids/${raid.id}`, { method: "DELETE" });
            setRaids((current) => current.filter((item) => item.id !== raid.id));
            setSignupsByRaid((current) => {
                const updated = { ...current };
                delete updated[raid.id];
                return updated;
            });
        } catch (requestError) {
            setError(requestError.message);
        }
    }

    return (
        <main className="board">
            <header className="board-header">
                <div>
                    <h1>WoW Raid Signup</h1>
                    <p>Bejelentkezve: {session.username}</p>
                </div>
                {isAdmin && (
                    <button onClick={() => setRaidForm({ raid: null })}>
                        Új raid
                    </button>
                )}
                <button onClick={onLogout}>Kijelentkezés</button>
            </header>

            {isAdmin && raidForm && (
                <RaidEventForm
                    key={raidForm.raid ? raidForm.raid.id : "new"}
                    raid={raidForm.raid}
                    saving={savingRaid}
                    onSave={saveRaid}
                    onCancel={() => setRaidForm(null)}
                />
            )}

            {error && <p className="error" role="alert">{error}</p>}

            {loading ? (
                <p>Raidek betöltése…</p>
            ) : raids.length === 0 ? (
                <p>Még nincs meghirdetett raid.</p>
            ) : (
                <section className="raid-list">
                    {raids.map((raid) => {
                        const signups = signupsByRaid[raid.id] ?? [];
                        const activeSignups = signups.filter(
                            (signup) => signup.status === "PENDING" || signup.status === "CONFIRMED"
                        );
                        const signupCounts = activeSignups.reduce((counts, signup) => {
                            counts[signup.combatRole] += 1;
                            return counts;
                        }, { TANK: 0, HEALER: 0, DPS: 0 });
                        const rosterLoaded = Object.prototype.hasOwnProperty.call(
                            signupsByRaid,
                            raid.id
                        );
                        const raidIsPast = new Date(raid.raidDate).getTime() <= Date.now();

                        return (
                            <article className="raid-card" key={raid.id}>
                                <h2>{raid.title}</h2>
                                <p>{new Date(raid.raidDate).toLocaleString("hu-HU")}</p>
                                <p>Nehézség: {raid.difficulty}</p>

                                <div className="raid-limits">
                                    <span>Tank: {raid.maxTanks}</span>
                                    <span>Healer: {raid.maxHealers}</span>
                                    <span>DPS: {raid.maxDps}</span>
                                </div>

                                <div className="raid-actions">
                                    <button onClick={() => toggleRoster(raid.id)}>
                                        {openRaidId === raid.id ? "Névsor bezárása" : "Névsor"}
                                    </button>
                                    <button
                                        disabled={raidIsPast}
                                        onClick={() => {
                                            setFormRaidId(formRaidId === raid.id ? null : raid.id);
                                            setError("");
                                        }}
                                    >
                                        {raidIsPast ? "Jelentkezés lezárult" : "Jelentkezés"}
                                    </button>
                                    {isAdmin && (
                                        <>
                                            <button onClick={() => setRaidForm({ raid })}>
                                                Szerkesztés
                                            </button>
                                            <button onClick={() => deleteRaid(raid)}>
                                                Törlés
                                            </button>
                                        </>
                                    )}
                                </div>

                                {formRaidId === raid.id && !raidIsPast && (
                                    <form
                                        className="signup-form"
                                        onSubmit={(event) => submitSignup(event, raid.id)}
                                    >
                                        <label>
                                            Karakternév
                                            <input
                                                required
                                                value={form.characterName}
                                                onChange={(event) => setForm({
                                                    ...form,
                                                    characterName: event.target.value
                                                })}
                                            />
                                        </label>

                                        <label>
                                            Kaszt
                                            <input
                                                required
                                                value={form.characterClass}
                                                onChange={(event) => setForm({
                                                    ...form,
                                                    characterClass: event.target.value
                                                })}
                                            />
                                        </label>

                                        <label>
                                            Szerepkör
                                            <select
                                                value={form.combatRole}
                                                onChange={(event) => setForm({
                                                    ...form,
                                                    combatRole: event.target.value
                                                })}
                                            >
                                                <option value="TANK">Tank</option>
                                                <option value="HEALER">Healer</option>
                                                <option value="DPS">DPS</option>
                                            </select>
                                        </label>

                                        <button type="submit">Jelentkezés elküldése</button>
                                    </form>
                                )}

                                {openRaidId === raid.id && (
                                    <section className="roster">
                                        <h3>Jelentkezők</h3>

                                        {rosterLoaded && (
                                            <div className="roster-capacity">
                                                <span>Tank: {signupCounts.TANK}/{raid.maxTanks}</span>
                                                <span>Healer: {signupCounts.HEALER}/{raid.maxHealers}</span>
                                                <span>DPS: {signupCounts.DPS}/{raid.maxDps}</span>
                                            </div>
                                        )}

                                        {loadingRaidId === raid.id ? (
                                            <p>Névsor betöltése…</p>
                                        ) : !rosterLoaded ? (
                                            <div>
                                                <p>A névsor betöltése nem sikerült.</p>
                                                <button
                                                    type="button"
                                                    onClick={() => loadSignups(raid.id)}
                                                >
                                                    Újrapróbálás
                                                </button>
                                            </div>
                                        ) : signups.length === 0 ? (
                                            <p>Még nincs jelentkező.</p>
                                        ) : (
                                            <ul>
                                                {signups.map((signup) => (
                                                    <li className="signup-row" key={signup.id}>
                                                        <span>
                                                            {signup.characterName} — {signup.characterClass},
                                                            {" "}{signup.combatRole}, {signup.status}
                                                            {signup.mine && " (te)"}
                                                        </span>
                                                        <div className="signup-actions">
                                                            {signup.mine && signup.status !== "DECLINED" && (
                                                                <button
                                                                    disabled={loadingRaidId === raid.id}
                                                                    onClick={() => mutateSignup(
                                                                        raid.id,
                                                                        signup.id,
                                                                        "DELETE"
                                                                    )}
                                                                >
                                                                    Visszavonás
                                                                </button>
                                                            )}
                                                            {isAdmin && signup.status === "PENDING" && (
                                                                <>
                                                                    <button
                                                                        disabled={loadingRaidId === raid.id}
                                                                        onClick={() => mutateSignup(
                                                                            raid.id,
                                                                            signup.id,
                                                                            "PUT",
                                                                            "CONFIRMED"
                                                                        )}
                                                                    >
                                                                        Megerősít
                                                                    </button>
                                                                    <button
                                                                        disabled={loadingRaidId === raid.id}
                                                                        onClick={() => mutateSignup(
                                                                            raid.id,
                                                                            signup.id,
                                                                            "PUT",
                                                                            "DECLINED"
                                                                        )}
                                                                    >
                                                                        Elutasít
                                                                    </button>
                                                                </>
                                                            )}
                                                        </div>
                                                    </li>
                                                ))}
                                            </ul>
                                        )}
                                    </section>
                                )}
                            </article>
                        );
                    })}
                </section>
            )}
        </main>
    );
}

export default RaidBoard;