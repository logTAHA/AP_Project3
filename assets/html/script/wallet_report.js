const ctx = document.getElementById("chart").getContext("2d");
const myChart = new Chart(ctx, {
    type: 'line',
    data: {
        labels: chartLabels,
        datasets: [{
            label: '',
            data: chartValues,
            fill: true,
            borderColor: '#fca311',
            backgroundColor: 'rgba(252, 143, 50, 0.23)',
            tension: 0.25,
            pointBackgroundColor: '#e6f9ff',
            pointBorderColor: '#006280',
            pointRadius: 6.5,
            pointHoverRadius: 10
        }]
        
    },
    options: {
        responsive: true,
        plugins: {
            legend: { display: false },
            tooltip: {
                backgroundColor: '#222831',
                titleColor: '#ffffff',
                bodyColor: '#eeeeee',
                titleFont: {
                    size: 17,
                    family: 'Visia Pro'
                },
                bodyFont: {
                    size: 16,
                    family: 'Visia Pro'
                },
                padding: 15,
                borderColor: '#fcd79c',
                borderWidth: 2,
                cornerRadius: 10,
                displayColors: false
            }
        },
        scales: {
            x: {
                ticks: { color: '#ffffff', font: { size: 18, family: 'Visia Pro'} },
                grid: { color: 'rgba(255,255,255,0.1)' }
            },
            y: {
                beginAtZero: true,
                ticks: { color: '#ffffff', font: { size: 18, family: 'Visia Pro'} },
                grid: { color: 'rgba(255,255,255,0.1)' }
            }
        },
        onClick: (evt) => {
            const points = myChart.getElementsAtEventForMode(evt, 'nearest', { intersect: true }, true);
            if (points.length) {
                const idx = points[0].index;
                const clickedDate = myChart.data.labels[idx];
                filterByDate(clickedDate);
            }
        }
    }
});

const table = document.getElementById('transactionsTable');

function populateTable(rowsData) {
    const existingRows = table.querySelectorAll('tr:not(:first-child)');
    existingRows.forEach(r => r.remove());
    rowsData.forEach(t => {
        const row = table.insertRow();
        row.setAttribute('data-date', t.date);
        row.innerHTML = `
            <td>${t.id}</td>
            <td style="color: ${t.type === 'transfer'
                ? (t.senderWalletId === 1 ? '#66bb6a'
                : (t.receiverWalletId === 1 ? '#ef5350' : '#aaaaaa'))
                : '#ffffff'};">${t.type}</td>
            <td>${t.amount.toFixed(2)}</td>
            <td>${t.date}</td>
        `;
    });
}

function filterByDate(selectedDate) {
    const allRows = Array.from(table.querySelectorAll('tr:not(:first-child)'));
    allRows.forEach(r => {
        r.style.display = (r.getAttribute('data-date') === selectedDate) ? '' : 'none';
    });
    document.getElementById('clearFilterBtn').style.display = 'inline-block';
}

document.getElementById('clearFilterBtn').addEventListener('click', () => {
    const allRows = Array.from(table.querySelectorAll('tr:not(:first-child)'));
    allRows.forEach(r => r.style.display = '');
    document.getElementById('clearFilterBtn').style.display = 'none';
});

function sortTable(columnIndex, type) {
    const rowsArray = Array.from(table.querySelectorAll('tr:not(:first-child)'));
    const asc = !table.querySelectorAll('th')[columnIndex].classList.contains('sort-asc');
    rowsArray.sort((a, b) => {
        let cellA = a.cells[columnIndex].innerText;
        let cellB = b.cells[columnIndex].innerText;
        if (type === 'number') {
            cellA = parseFloat(cellA) || 0;
            cellB = parseFloat(cellB) || 0;
        }
        return asc ? (cellA > cellB ? 1 : cellA < cellB ? -1 : 0)
                   : (cellA < cellB ? 1 : cellA > cellB ? -1 : 0);
    });
    rowsArray.forEach(r => r.remove());
    rowsArray.forEach(r => table.appendChild(r));
    Array.from(table.querySelectorAll('th')).forEach((th, idx) => {
        th.classList.remove('sort-asc', 'sort-desc');
        if (idx == columnIndex) th.classList.add(asc ? 'sort-asc' : 'sort-desc');
    });
}

Array.from(table.querySelectorAll('th')).forEach((th, idx) => {
    const col = th.getAttribute('data-col');
    const type = (col === 'id' || col === 'amount') ? 'number' : 'string';
    th.addEventListener('click', () => sortTable(idx, type));
});

populateTable(data);
