
const $ = id => document.getElementById(id);

let role = null;
let students = [];
let activeTab = 'student';

const api = async (url, opts = {}) => {
    const r = await fetch(url, {
        ...opts,
        credentials: 'same-origin',
        headers: {
            'Content-Type': 'application/json',
            ...(opts.headers || {})
        }
    });

    let data = null;
    try {
        data = await r.json();
    } catch {}

    if (!r.ok) {
        throw new Error(data?.message || 'Request failed.');
    }

    return data;
};

function esc(v) {
    return String(v ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

function showLogin() {
    $('loginView').classList.remove('hidden');
    $('dashboardView').classList.add('hidden');
    $('logoutBtn').classList.add('hidden');
    $('pageTitle').textContent = 'Academic overview';
}

document.querySelectorAll('.tab').forEach(b => {
    b.onclick = () => {
        activeTab = b.dataset.tab;

        document.querySelectorAll('.tab').forEach(x =>
            x.classList.toggle('selected', x === b)
        );

        $('studentForm').classList.toggle('hidden', activeTab !== 'student');
        $('staffForm').classList.toggle('hidden', activeTab !== 'staff');
        $('loginMsg').textContent = '';
    };
});

// STUDENT LOGIN
$('studentForm').onsubmit = async e => {
    e.preventDefault();

    try {
        await api('/api/auth/student', {
            method: 'POST',
            body: JSON.stringify({
                fullName: $('studentName').value,
                registerNumber: $('studentReg').value
            })
        });

        role = 'STUDENT';
        await loadStudent();

    } catch (x) {
        $('loginMsg').textContent = x.message;
    }
};

// STAFF LOGIN
$('staffForm').onsubmit = async e => {
    e.preventDefault();

    try {
        await api('/api/auth/staff', {
            method: 'POST',
            body: JSON.stringify({
                username: $('staffUser').value,
                password: $('staffPass').value
            })
        });

        role = 'STAFF';
        await loadStaff();

    } catch (x) {
        $('loginMsg').textContent = x.message;
    }
};

// LOGOUT
$('logoutBtn').onclick = async () => {
    try {
        await api('/api/auth/logout', { method: 'POST' });
        role = null;
        showLogin();
    } catch (e) {
        alert(e.message);
    }
};

// NAVIGATION
$('navHome').onclick = () => {
    if (role === 'STAFF') loadStaff();
    else if (role === 'STUDENT') loadStudent();
};

$('navStudents').onclick = () => {
    if (role === 'STAFF') {
        $('staffTools').scrollIntoView({ behavior: 'smooth' });
    }
};

function setDashboard() {
    $('loginView').classList.add('hidden');
    $('dashboardView').classList.remove('hidden');
    $('logoutBtn').classList.remove('hidden');
}

function kpi(label, value, sub) {
    return `
        <div class="kpi">
            <small>${label}</small>
            <strong>${value}</strong>
            <span>${sub}</span>
        </div>
    `;
}

// OVERALL TOP THREE - ALL DEPARTMENTS
function topCards(list) {
    const sorted = [...list].sort((a, b) =>
        Number(b.average) - Number(a.average) ||
        String(a.registerNumber).localeCompare(String(b.registerNumber))
    );

    let previousAverage = null;
    let currentRank = 0;

    const ranked = sorted.map((s, index) => {
        const average = Number(s.average);

        if (previousAverage === null || average !== previousAverage) {
            currentRank = index + 1;
        }

        previousAverage = average;

        return {
            ...s,
            overallRank: currentRank
        };
    });

    const topThree = ranked.filter(s => s.overallRank <= 3);

    $('topThree').innerHTML = topThree.map(s => `
        <div class="top-card">
            <span class="medal">
                ${s.overallRank === 1 ? '🏆' :
                  s.overallRank === 2 ? '🥈' : '🥉'}
            </span>

            <h3>${esc(s.fullName)}</h3>

            <p>${esc(s.department)} · ${esc(s.academicYear)}</p>

            <strong>${Number(s.average).toFixed(2)}%</strong>

            <p>Overall Rank ${s.overallRank}</p>
        </div>
    `).join('') || '<p class="muted">No student records yet.</p>';
}

// DEPARTMENT AND YEAR TOP THREE
function departmentYearRankings(list) {
    const groups = {};

    list.forEach(s => {
        const key = `${s.department}|||${s.academicYear}`;

        if (!groups[key]) groups[key] = [];

        groups[key].push(s);
    });

    const entries = Object.entries(groups);

    $('departmentRankings').innerHTML = entries.map(([key, group]) => {
        const [department, year] = key.split('|||');

        const sorted = [...group].sort((a, b) =>
            Number(a.rank) - Number(b.rank)
        );

        return `
            <div class="panel ranking-panel">
                <div class="panel-head">
                    <div>
                        <span class="eyebrow">DEPARTMENT LEADERBOARD</span>
                        <h2>${esc(department)} · ${esc(year)}</h2>
                    </div>

                    <span class="grade">TOP 3</span>
                </div>

                <div class="ranking-list">
                    ${sorted.filter(s => Number(s.rank) <= 3).map(s => `
                        <div class="ranking-row">
                            <strong>
                                ${Number(s.rank) === 1 ? '🥇' :
                                  Number(s.rank) === 2 ? '🥈' : '🥉'}
                            </strong>

                            <div>
                                <b>${esc(s.fullName)}</b>
                                <small>${esc(s.registerNumber)}</small>
                            </div>

                            <span>Rank ${s.rank}</span>

                            <b>${Number(s.average).toFixed(2)}%</b>
                        </div>
                    `).join('') || '<p class="muted">No rankings available.</p>'}
                </div>
            </div>
        `;
    }).join('') || '<p class="muted">No department rankings yet.</p>';
}

// STAFF DASHBOARD
async function loadStaff() {
    try {
        const d = await api('/api/dashboard');

        students = d.students || [];

        setDashboard();

        $('pageTitle').textContent = 'Academic overview';
        $('staffTools').classList.remove('hidden');
        $('leaderboard').classList.remove('hidden');
        $('studentResult').classList.add('hidden');
        $('studentWelcome').classList.add('hidden');

        $('kpis').innerHTML =
            kpi('TOTAL STUDENTS', d.totalStudents, 'Registered learners') +
            kpi('CLASS AVERAGE',
                Number(d.classAverage).toFixed(2) + '%',
                'Across all students') +
            kpi('HIGHEST MARK',
                Number(d.highestMark).toFixed(2),
                'Best individual subject mark') +
            kpi('LOWEST MARK',
                Number(d.lowestMark).toFixed(2),
                'Lowest individual subject mark');

        $('studentRows').innerHTML = students.map(s => `
            <tr>
                <td><b>#${s.rank}</b></td>
                <td><b>${esc(s.fullName)}</b></td>
                <td>${esc(s.registerNumber)}</td>
                <td>${esc(s.department)}</td>
                <td>${esc(s.academicYear)}</td>
                <td>${s.mark1}</td>
                <td>${s.mark2}</td>
                <td>${s.mark3}</td>
                <td>${s.mark4}</td>
                <td>${s.mark5}</td>
                <td>${s.mark6}</td>
                <td><b>${s.total}</b></td>
                <td><b>${Number(s.average).toFixed(2)}</b></td>
                <td><span class="grade">${esc(s.grade)}</span></td>

                <td>
                    <button class="action"
                        onclick="editStudent(${s.id})">Edit</button>

                    <button class="action delete"
                        onclick="deleteStudent(${s.id})">Delete</button>
                </td>
            </tr>
        `).join('') ||
        '<tr><td colspan="15">No students added yet.</td></tr>';

        topCards(students);
        departmentYearRankings(students);

    } catch (e) {
        $('loginMsg').textContent = e.message;
        alert('Staff dashboard error: ' + e.message);
    }
}

// STUDENT DASHBOARD
async function loadStudent() {
    try {
        const s = await api('/api/me');

        setDashboard();

        $('pageTitle').textContent = 'My results';
        $('staffTools').classList.add('hidden');
        $('leaderboard').classList.add('hidden');
        $('studentWelcome').classList.remove('hidden');
        $('studentResult').classList.remove('hidden');

        $('studentWelcome').innerHTML = `
            <span class="eyebrow">STUDENT PORTAL</span>

            <h2>Welcome, ${esc(s.fullName)}</h2>

            <p class="muted">
                ${esc(s.registerNumber)} ·
                ${esc(s.department)} ·
                ${esc(s.academicYear)} ·
                Department & Year Rank #${s.rank}
            </p>
        `;

        $('kpis').innerHTML =
            kpi('TOTAL MARKS', `${s.total}/600`, 'Across six marks') +
            kpi('OVERALL AVERAGE',
                Number(s.average).toFixed(2) + '%',
                'Your performance') +
            kpi('CLASS RANK', '#' + s.rank,
                'Department and year rank') +
            kpi('GRADE', s.grade, 'Overall grade');

        const marks = [
            ['Mark 1', s.mark1],
            ['Mark 2', s.mark2],
            ['Mark 3', s.mark3],
            ['Mark 4', s.mark4],
            ['Mark 5', s.mark5],
            ['Mark 6', s.mark6]
        ];

        $('studentResult').innerHTML = `
            <div class="panel">
                <div class="panel-head">
                    <div>
                        <span class="eyebrow">MARKS BREAKDOWN</span>
                        <h2>Your academic performance</h2>
                    </div>

                    <span class="grade">${esc(s.grade)}</span>
                </div>

                <div class="result-grid">
                    ${marks.map(([name, value]) => `
                        <div class="result-item">
                            <small>${name}</small>
                            <b>${value}/100</b>

                            <div class="bar">
                                <i style="width:${Math.max(0, Math.min(100, Number(value)))}%"></i>
                            </div>
                        </div>
                    `).join('')}

                    <div class="result-item">
                        <small>Total</small>
                        <b>${s.total}/600</b>
                    </div>

                    <div class="result-item">
                        <small>Average</small>
                        <b>${s.average}%</b>
                    </div>

                    <div class="result-item">
                        <small>Highest mark</small>
                        <b>${s.highestMark}</b>
                    </div>

                    <div class="result-item">
                        <small>Lowest mark</small>
                        <b>${s.lowestMark}</b>
                    </div>
                </div>
            </div>
        `;

    } catch (e) {
        $('loginMsg').textContent = e.message;
        alert('Student dashboard error: ' + e.message);
    }
}

// ADD STUDENT
$('addBtn').onclick = () => openModal();

$('closeModal').onclick = () =>
    $('modal').classList.add('hidden');

function openModal(s = null) {
    $('modalTitle').textContent = s ? 'Edit student' : 'Add student';

    $('editId').value = s?.id || '';
    $('fName').value = s?.fullName || '';
    $('fReg').value = s?.registerNumber || '';
    $('fDept').value = s?.department || '';
    $('fYear').value = s?.academicYear || '';

    for (let i = 1; i <= 6; i++) {
        $(`fM${i}`).value = s?.[`mark${i}`] ?? '';
    }

    $('formMsg').textContent = '';
    $('modal').classList.remove('hidden');
}

// EDIT STUDENT
window.editStudent = id => {
    const student = students.find(s => String(s.id) === String(id));

    if (student) openModal(student);
};

// DELETE STUDENT
window.deleteStudent = async id => {
    const s = students.find(x => String(x.id) === String(id));

    if (!confirm(`Delete ${s?.fullName || 'this student'}? This cannot be undone.`)) {
        return;
    }

    try {
        await api('/api/students/' + id, {
            method: 'DELETE'
        });

        await loadStaff();

    } catch (e) {
        alert(e.message);
    }
};

// SAVE NEW OR UPDATED STUDENT
$('studentFormEdit').onsubmit = async e => {
    e.preventDefault();

    const id = $('editId').value;

    const body = {
        fullName: $('fName').value.trim(),
        registerNumber: $('fReg').value.trim(),
        department: $('fDept').value.trim(),
        academicYear: $('fYear').value
    };

    for (let i = 1; i <= 6; i++) {
        body[`mark${i}`] = Number($(`fM${i}`).value);
    }

    try {
        await api(
            id ? '/api/students/' + id : '/api/students',
            {
                method: id ? 'PUT' : 'POST',
                body: JSON.stringify(body)
            }
        );

        $('modal').classList.add('hidden');

        await loadStaff();

    } catch (x) {
        $('formMsg').textContent = x.message;
    }
};

// INITIAL PAGE
showLogin();
