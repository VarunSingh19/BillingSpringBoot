let cachedItems = [];
let allBills = [];
let allItems = [];

const summaryElements = {
    items: document.getElementById('total-items-value'),
    bills: document.getElementById('total-bills-value'),
    revenue: document.getElementById('total-revenue-value')
};

const invoiceContainer = document.getElementById('invoice-container');
const companyProfile = {
    name: 'Sunrise Traders Pvt. Ltd.',
    addressLines: ['Plot 21, Industrial Area', 'Navi Mumbai, Maharashtra 400709'],
    contact: 'Phone: +91 98765 43210 · Email: billing@sunrisetraders.in',
    gstNumber: '27AAACB2230M1Z5'
};

function buildBillEndpoint(billIdentifier) {
    return `/bills/${encodeURIComponent(billIdentifier)}`;
}

function formatCurrency(value) {
    const numericValue = Number(value);
    const safeValue = Number.isFinite(numericValue) ? numericValue : 0;
    return `₹${safeValue.toFixed(2)}`;
}

function escapeHtml(value) {
    const stringValue = String(value ?? '');
    const htmlEscapes = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };
    return stringValue.replace(/[&<>"']/g, char => htmlEscapes[char]);
}

function normalizeInvoiceBill(rawBill) {
    const transportationCost = Number(rawBill.transportationCost) || 0;
    const items = (rawBill.items || []).map(item => {
        const quantity = Number(item.quantity) || 0;
        const rate = Number(item.rate) || 0;
        const amountSource = item.amount ?? quantity * rate;
        const amount = Number(amountSource) || 0;
        return {
            itemName: item.itemName,
            quantity,
            rate,
            amount
        };
    });

    const derivedTotals = items.reduce((totals, item) => {
        totals.subtotal += item.amount;
        return totals;
    }, { subtotal: 0 });

    const totalAmount = Number(rawBill.totalAmount ?? derivedTotals.subtotal) || 0;
    const gstAmount = Number(rawBill.gstAmount ?? totalAmount * 0.18) || 0;
    const grandTotal = Number(rawBill.grandTotal ?? totalAmount + gstAmount + transportationCost) || 0;

    const createdOn = rawBill.createdAt ? new Date(rawBill.createdAt) : new Date();

    return {
        ...rawBill,
        transportationCost,
        items,
        totalAmount,
        gstAmount,
        grandTotal,
        createdOn
    };
}

invoiceContainer.addEventListener('click', event => {
    if (event.target === invoiceContainer) {
        closeInvoiceModal();
    }
});

function activateTab(tabName) {
    document.querySelectorAll('.tab-button').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.tab === tabName);
    });
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.toggle('hidden', tab.id !== `${tabName}-tab`);
    });
}

document.addEventListener('DOMContentLoaded', () => {
    loadItems();
    loadBills();
    registerSearchHandlers();
});

document.getElementById('item-form').addEventListener('submit', e => {
    e.preventDefault();
    const name = document.getElementById('item-name').value.trim();
    const hsn = document.getElementById('item-hsn').value.trim();
    const type = document.getElementById('item-type').value;
    const itemId = document.getElementById('item-id');
    const method = itemId ? 'PUT' : 'POST';
    const url = itemId ? `/items/${itemId.value}` : '/items';

    fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, hsnNumber: hsn, type })
    })
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                alert(data.error);
                return;
            }
            loadItems();
            document.getElementById('item-form').reset();
            cancelItemEdit();
        })
        .catch(error => alert('Error: ' + error));
});

document.getElementById('bill-form').addEventListener('submit', e => {
    e.preventDefault();
    const billNumber = document.getElementById('bill-number').value.trim();
    const partyName = document.getElementById('party-name').value.trim();
    const gstNumber = document.getElementById('gst-number').value.trim();
    const transportationCost = parseFloat(document.getElementById('transportation-cost').value) || 0;
    const billId = document.getElementById('bill-id');
    const method = billId ? 'PUT' : 'POST';
    const url = billId ? `/bills/${billId.value}` : '/bills';

    const items = [];
    let invalidItems = false;
    document.querySelectorAll('.bill-item-row').forEach(row => {
        const select = row.querySelector('.item-select');
        const quantityInput = row.querySelector('.quantity');
        const rateInput = row.querySelector('.rate');
        const selectedItemName = select ? select.value : '';
        const quantity = parseInt(quantityInput.value, 10);
        const rate = parseFloat(rateInput.value);

        if (!selectedItemName || !Number.isFinite(quantity) || quantity <= 0 || !Number.isFinite(rate) || rate <= 0) {
            invalidItems = true;
            row.classList.add('has-error');
            return;
        }

        row.classList.remove('has-error');
        items.push({ itemName: selectedItemName, quantity, rate });
    });

    if (invalidItems || items.length === 0) {
        alert('Please ensure each bill item has a selected item, positive quantity, and rate.');
        return;
    }

    fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ billNumber, partyName, gstNumber, transportationCost, items })
    })
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                alert(data.error);
                return;
            }
            loadBills();
            resetBillForm();
        })
        .catch(error => alert('Error: ' + error));
});

function registerSearchHandlers() {
    document.getElementById('item-search').addEventListener('input', event => {
        const query = event.target.value.trim().toLowerCase();
        const filteredItems = allItems.filter(item =>
            item.name.toLowerCase().includes(query) || item.hsnNumber.toLowerCase().includes(query)
        );
        renderItems(filteredItems);
    });

    document.getElementById('bill-search').addEventListener('input', event => {
        const query = event.target.value.trim().toLowerCase();
        const filteredBills = allBills.filter(bill =>
            bill.billNumber.toLowerCase().includes(query) || bill.partyName.toLowerCase().includes(query)
        );
        renderBills(filteredBills);
    });
}

function loadItems() {
    fetch('/items')
        .then(response => response.json())
        .then(items => {
            cachedItems = items;
            allItems = items;
            renderItems(items);
            populateItemSelects();
            updateSummaryCards();
        });
}

function renderItems(items) {
    const list = document.getElementById('items-list');
    list.innerHTML = '';

    if (!items.length) {
        list.innerHTML = '<p>No items found. Add your first product to begin.</p>';
        return;
    }

    items.forEach(item => {
        const div = document.createElement('div');
        div.className = 'item-card';
        div.innerHTML = `
            <div>
                <h3>${item.name}</h3>
                <div class="card-meta">HSN: ${item.hsnNumber} · Unit: ${item.type}</div>
            </div>
            <div class="card-actions">
                <button class="btn-edit" onclick="editItem(${item.id}, '${item.name}', '${item.hsnNumber}', '${item.type}')">Edit</button>
                <button class="btn-delete" onclick="deleteItem(${item.id})">Delete</button>
            </div>
        `;
        list.appendChild(div);
    });
}

function loadBills() {
    fetch('/bills')
        .then(response => response.json())
        .then(bills => {
            allBills = bills;
            renderBills(bills);
            updateSummaryCards();
        });
}

function renderBills(bills) {
    const list = document.getElementById('bills-list');
    list.innerHTML = '';

    if (!bills.length) {
        list.innerHTML = '<p>No bills generated yet. Create a bill to see it listed here.</p>';
        return;
    }

    bills.forEach(bill => {
        const div = document.createElement('div');
        div.className = 'bill-card';
        div.innerHTML = `
            <div>
                <h3>${bill.billNumber}</h3>
                <div class="card-meta">${bill.partyName} · Total: ${formatCurrency(bill.grandTotal)}</div>
            </div>
            <div class="card-actions">
                <button class="btn-edit" onclick="editBill('${bill.billNumber}')">Edit</button>
                <button class="btn-download" onclick="downloadInvoice('${bill.billNumber}')">View / PDF</button>
                <button class="btn-delete" onclick="deleteBill('${bill.billNumber}')">Delete</button>
            </div>
        `;
        list.appendChild(div);
    });
}

function updateSummaryCards() {
    summaryElements.items.textContent = allItems.length;
    summaryElements.bills.textContent = allBills.length;
    const totalRevenue = allBills.reduce((sum, bill) => sum + (bill.grandTotal || 0), 0);
    summaryElements.revenue.textContent = totalRevenue.toFixed(2);
}

function populateItemSelect(selectElement) {
    if (!selectElement) return;
    selectElement.innerHTML = '<option value="">Select Item</option>';
    cachedItems.forEach(item => {
        const option = document.createElement('option');
        option.value = item.name;
        option.textContent = `${item.name} (HSN: ${item.hsnNumber}, ${item.type})`;
        selectElement.appendChild(option);
    });
}

function populateItemSelects() {
    document.querySelectorAll('.item-select').forEach(select => populateItemSelect(select));
}

function deleteItem(id) {
    if (!confirm('Delete item?')) return;
    fetch(`/items/${id}`, { method: 'DELETE' })
        .then(() => loadItems());
}

function deleteBill(billNumber) {
    if (!confirm('Delete bill?')) return;
    fetch(buildBillEndpoint(billNumber), { method: 'DELETE' })
        .then(() => loadBills());
}

function viewBill(billNumber) {
    fetch(buildBillEndpoint(billNumber))
        .then(response => response.json())
        .then(bill => {
            alert(`Bill Number: ${bill.billNumber}\nParty: ${bill.partyName}`);
        });
}

function resetBillItems() {
    const billItems = document.getElementById('bill-items');
    billItems.innerHTML = '';
    addItem();
}

function createBillItemRow(selectedName = '', quantity = '', rate = '') {
    const row = document.createElement('div');
    row.className = 'bill-item-row';
    row.innerHTML = `
        <select class="item-select" required>
            <option value="">Select Item</option>
        </select>
        <input type="number" class="quantity" placeholder="Qty" min="1" value="${quantity}" required>
        <input type="number" class="rate" placeholder="Rate" step="0.01" value="${rate}" required>
        <button type="button" class="remove-button" aria-label="Remove item">✕</button>
    `;
    const select = row.querySelector('.item-select');
    populateItemSelect(select);
    if (selectedName) {
        select.value = selectedName;
    }
    row.querySelector('.remove-button').addEventListener('click', () => row.remove());
    return row;
}

function addItem() {
    const billItems = document.getElementById('bill-items');
    const newRow = createBillItemRow();
    billItems.appendChild(newRow);
}

function removeItem(button) {
    button.parentElement.remove();
}

function editItem(id, name, hsn, type) {
    document.getElementById('item-name').value = name;
    document.getElementById('item-hsn').value = hsn;
    document.getElementById('item-type').value = type;
    let hidden = document.getElementById('item-id');
    if (!hidden) {
        hidden = document.createElement('input');
        hidden.type = 'hidden';
        hidden.id = 'item-id';
        document.getElementById('item-form').appendChild(hidden);
    }
    hidden.value = id;
    document.querySelector('#item-form button[type="submit"]').textContent = 'Update Item';
    activateTab('items');
}

function cancelItemEdit() {
    const hidden = document.getElementById('item-id');
    if (hidden) hidden.remove();
    document.querySelector('#item-form button[type="submit"]').textContent = 'Add Item';
}

function editBill(billNumber) {
    fetch(buildBillEndpoint(billNumber))
        .then(response => response.json())
        .then(bill => {
            activateTab('bills');
            document.getElementById('bill-number').value = bill.billNumber;
            document.getElementById('party-name').value = bill.partyName;
            document.getElementById('gst-number').value = bill.gstNumber;
            document.getElementById('transportation-cost').value = bill.transportationCost;
            const billItems = document.getElementById('bill-items');
            billItems.innerHTML = '';
            bill.items.forEach(item => {
                const row = createBillItemRow(item.itemName, item.quantity, item.rate);
                billItems.appendChild(row);
            });
            let hidden = document.getElementById('bill-id');
            if (!hidden) {
                hidden = document.createElement('input');
                hidden.type = 'hidden';
                hidden.id = 'bill-id';
                document.getElementById('bill-form').appendChild(hidden);
            }
            hidden.value = billNumber;
            document.querySelector('#bill-form button[type="submit"]').textContent = 'Update Bill';
        });
}

function resetBillForm() {
    document.getElementById('bill-form').reset();
    const hidden = document.getElementById('bill-id');
    if (hidden) hidden.remove();
    document.querySelector('#bill-form button[type="submit"]').textContent = 'Create Bill';
    resetBillItems();
}

function downloadInvoice(billNumber) {
    fetch(buildBillEndpoint(billNumber))
        .then(response => response.json())
        .then(bill => {
            const normalizedBill = normalizeInvoiceBill(bill);
            renderInvoiceModal(normalizedBill);
        })
        .catch(() => alert('Unable to load the bill for PDF generation.'));
}

function buildInvoiceHtml(bill) {
    const rowsHtml = bill.items.map((item, index) => `
        <tr>
            <td>${index + 1}</td>
            <td>${escapeHtml(item.itemName)}</td>
            <td>${item.quantity}</td>
            <td>${formatCurrency(item.rate)}</td>
            <td>${formatCurrency(item.amount)}</td>
        </tr>
    `).join('');

    const transportRow = bill.transportationCost > 0 ? `
        <div>
            <span>Transportation Cost</span>
            <span>${formatCurrency(bill.transportationCost)}</span>
        </div>
    ` : '';

    return `
        <div class="invoice-modal" id="invoice-modal">
            <div class="invoice-header">
                <div>
                    <h2>${escapeHtml(companyProfile.name)}</h2>
                    <p>${escapeHtml(companyProfile.addressLines.join(' · '))}</p>
                </div>
                <div>
                    <p>${escapeHtml(companyProfile.contact)}</p>
                    <p>GSTIN: ${escapeHtml(companyProfile.gstNumber)}</p>
                </div>
            </div>
            <div class="invoice-body">
                <div class="invoice-grid">
                    <div>
                        <span>Invoice Number</span>
                        <span>${escapeHtml(bill.billNumber)}</span>
                    </div>
                    <div>
                        <span>Invoice Date</span>
                        <span>${bill.createdOn.toLocaleDateString()}</span>
                    </div>
                    <div>
                        <span>Bill To</span>
                        <span>${escapeHtml(bill.partyName)}</span>
                    </div>
                    <div>
                        <span>GST Number</span>
                        <span>${escapeHtml(bill.gstNumber)}</span>
                    </div>
                    ${transportRow}
                    <div>
                        <span>Total Items</span>
                        <span>${bill.items.length}</span>
                    </div>
                </div>
                <table class="invoice-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Description</th>
                            <th>Qty</th>
                            <th>Rate</th>
                            <th>Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${rowsHtml}
                    </tbody>
                </table>
            </div>
            <div class="invoice-footer">
                <div class="invoice-actions">
                    <button class="ghost-button" type="button" data-close-invoice>Close</button>
                </div>
                <div class="invoice-totals">
                    <span>Subtotal: ${formatCurrency(bill.totalAmount)}</span>
                    <span>GST (18%): ${formatCurrency(bill.gstAmount)}</span>
                    <span><strong>Grand Total: ${formatCurrency(bill.grandTotal)}</strong></span>
                </div>
            </div>
        </div>
    `;
}

function renderInvoiceModal(bill) {
    invoiceContainer.innerHTML = buildInvoiceHtml(bill);
    invoiceContainer.classList.remove('hidden');

    const closeButton = invoiceContainer.querySelector('[data-close-invoice]');
    if (closeButton) {
        closeButton.addEventListener('click', closeInvoiceModal, { once: true });
    }

    generateInvoicePdf(bill);
}

function generateInvoicePdf(bill) {
    const invoiceElement = document.getElementById('invoice-modal');
    if (!invoiceElement) {
        alert('Invoice layout is not ready yet. Please try again.');
        return;
    }

    const options = {
        margin: 12,
        filename: `${bill.billNumber}.pdf`,
        image: { type: 'jpeg', quality: 0.98 },
        html2canvas: { scale: 2, useCORS: true },
        jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
    };

    requestAnimationFrame(() => {
        html2pdf()
            .set(options)
            .from(invoiceElement)
            .save()
            .then(closeInvoiceModal)
            .catch(() => {
                alert('Unable to export invoice as PDF. Please try again.');
                closeInvoiceModal();
            });
    });
}

function closeInvoiceModal() {
    invoiceContainer.classList.add('hidden');
    invoiceContainer.innerHTML = '';
}

resetBillItems();