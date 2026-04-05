// API Configuration
const API_BASE_URL = 'http://localhost:8080';
let authToken = localStorage.getItem('authToken');
let currentUser = null;

function parseAmount(value) {
    const amount = Number(value);
    return Number.isFinite(amount) ? amount : NaN;
}

function isValidAmount(value) {
    const amount = parseAmount(value);
    if (!Number.isFinite(amount) || amount <= 0) {
        return false;
    }
    return /^\d+(\.\d{1,2})?$/.test(String(value).trim());
}

function parseErrorMessage(payload, fallback) {
    if (!payload) return fallback;
    if (typeof payload === 'string') return payload;
    return payload.message || payload.error || fallback;
}

async function handleApiError(response, fallback) {
    let payload = null;
    try {
        payload = await response.json();
    } catch (e) {
        payload = null;
    }
    throw new Error(parseErrorMessage(payload, fallback));
}

function ensureAuthenticated() {
    if (!authToken) {
        logout();
        throw new Error('Session expired. Please login again.');
    }
}

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
        try {
            currentUser = JSON.parse(savedUser);
        } catch (e) {
            currentUser = null;
        }
    }

    if (authToken) {
        showDashboard();
        loadCurrentUser();
        loadBalance();
        loadTransactions();
    } else {
        showAuth();
    }

    // Form event listeners
    const formLogin = document.getElementById('formLogin');
    const formRegister = document.getElementById('formRegister');
    const formTopup = document.getElementById('formTopup');
    const formWithdraw = document.getElementById('formWithdraw');
    const formTransfer = document.getElementById('formTransfer');
    const logoutBtn = document.getElementById('logoutBtn');
    const sendEmailOtpBtn = document.getElementById('sendEmailOtpBtn');
    const verifyEmailOtpBtn = document.getElementById('verifyEmailOtpBtn');

    if (formLogin) formLogin.addEventListener('submit', handleLogin);
    if (formRegister) formRegister.addEventListener('submit', handleRegister);
    if (formTopup) formTopup.addEventListener('submit', handleTopup);
    if (formWithdraw) formWithdraw.addEventListener('submit', handleWithdraw);
    if (formTransfer) formTransfer.addEventListener('submit', handleTransfer);
    if (logoutBtn) logoutBtn.addEventListener('click', logout);
    if (sendEmailOtpBtn) sendEmailOtpBtn.addEventListener('click', () => sendOtp('EMAIL'));
    if (verifyEmailOtpBtn) verifyEmailOtpBtn.addEventListener('click', () => verifyOtp('EMAIL'));
});

// Toggle between login and register forms
function toggleForms() {
    document.getElementById('loginForm').style.display = 
        document.getElementById('loginForm').style.display === 'none' ? 'block' : 'none';
    document.getElementById('registerForm').style.display = 
        document.getElementById('registerForm').style.display === 'none' ? 'block' : 'none';
}

// Show Auth Section
function showAuth() {
    document.getElementById('authSection').style.display = 'block';
    document.getElementById('dashboardSection').classList.remove('active');
    document.getElementById('logoutBtn').classList.add('d-none');
}

// Show Dashboard
function showDashboard() {
    document.getElementById('authSection').style.display = 'none';
    document.getElementById('dashboardSection').classList.add('active');
    document.getElementById('logoutBtn').classList.remove('d-none');
}

function setVerificationStatus(user) {
    const emailStatus = document.getElementById('emailStatus');

    const emailOk = Boolean(user && user.emailVerified);

    emailStatus.textContent = emailOk ? 'Verified' : 'Pending';
    emailStatus.className = emailOk ? 'status-ok' : 'status-pending';

    const panel = document.getElementById('verificationPanel');
    panel.style.display = emailOk ? 'none' : 'block';
}

function updateUserDisplay(user) {
    const identity = user && user.fullName
        ? `${user.fullName} (${user.email || ''})`
        : (user && user.email ? user.email : '-');
    document.getElementById('userEmail').textContent = identity;
    setVerificationStatus(user || {});
}

async function loadCurrentUser() {
    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/auth/me`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
                logout();
                return;
            }
            throw new Error('Failed to load user profile');
        }

        const user = await response.json();
        currentUser = user;
        localStorage.setItem('currentUser', JSON.stringify(user));
        updateUserDisplay(user);
    } catch (err) {
        console.error('Profile load error:', err);
    }
}

function getIdentifierForChannel(channel) {
    if (!currentUser) {
        throw new Error('Login required');
    }
    if (channel !== 'EMAIL') {
        throw new Error('Only EMAIL OTP is enabled');
    }
    return currentUser.email;
}

async function sendOtp(channel) {
    try {
        if (!authToken) {
            throw new Error('Please login first');
        }
        if (channel !== 'EMAIL') {
            throw new Error('Only EMAIL OTP is enabled');
        }
        const identifier = getIdentifierForChannel(channel);
        const response = await fetch(`${API_BASE_URL}/auth/otp/send`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ identifier, channel })
        });

        if (!response.ok) {
            await handleApiError(response, 'Failed to send OTP');
        }

        const payload = await response.json();
        showMessage('verificationSuccess', payload.message);
        showMessage('verificationError', '', true);
    } catch (err) {
        showMessage('verificationError', 'Error: ' + err.message, true);
    }
}

async function verifyOtp(channel) {
    try {
        if (!authToken) {
            throw new Error('Please login first');
        }
        if (channel !== 'EMAIL') {
            throw new Error('Only EMAIL OTP is enabled');
        }
        const identifier = getIdentifierForChannel(channel);
        const inputId = 'emailOtpInput';
        const otp = document.getElementById(inputId).value.trim();

        if (!/^\d{6}$/.test(otp)) {
            throw new Error('Enter a valid 6-digit OTP');
        }

        const response = await fetch(`${API_BASE_URL}/auth/otp/verify`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ identifier, channel, otp })
        });

        if (!response.ok) {
            await handleApiError(response, 'Failed to verify OTP');
        }

        const payload = await response.json();
        showMessage('verificationSuccess', payload.message);
        showMessage('verificationError', '', true);
        document.getElementById(inputId).value = '';
        await loadCurrentUser();
    } catch (err) {
        showMessage('verificationError', 'Error: ' + err.message, true);
    }
}

// Handle Login
async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) {
            throw new Error('Invalid credentials');
        }

        const data = await response.json();
        authToken = data.accessToken;
        currentUser = {
            id: data.id,
            email: data.email,
            fullName: data.fullName,
            phoneNumber: data.phoneNumber,
            emailVerified: data.emailVerified,
            phoneVerified: data.phoneVerified
        };
        
        localStorage.setItem('authToken', authToken);
        localStorage.setItem('currentUser', JSON.stringify(currentUser));
        document.getElementById('formLogin').reset();
        
        showDashboard();
        updateUserDisplay(currentUser);
        loadCurrentUser();
        loadBalance();
        loadTransactions();
    } catch (err) {
        alert('Login failed: ' + err.message);
    }
}

// Handle Register
async function handleRegister(e) {
    e.preventDefault();
    const fullName = document.getElementById('registerName').value;
    const email = document.getElementById('registerEmail').value;
    const phoneNumber = document.getElementById('registerPhone').value;
    const password = document.getElementById('registerPassword').value;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ fullName, email, phoneNumber, password })
        });

        if (!response.ok) {
            throw new Error('Registration failed');
        }

        alert('Registration successful! Please login.');
        document.getElementById('formRegister').reset();
        toggleForms();
    } catch (err) {
        alert('Registration failed: ' + err.message);
    }
}

// Load Balance
async function loadBalance() {
    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/wallet/balance`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
                logout();
                return;
            }
            throw new Error('Failed to load balance');
        }
        
        const data = await response.json();
        const rawBalance = typeof data === 'number' || typeof data === 'string' ? data : data.balance;
        const balance = parseAmount(rawBalance);
        document.getElementById('balanceAmount').textContent = Number.isFinite(balance)
            ? balance.toFixed(2)
            : '0.00';
    } catch (err) {
        console.error('Balance load error:', err);
        document.getElementById('balanceAmount').textContent = '0.00';
    }
}

// Load Transactions
async function loadTransactions() {
    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/wallet/transactions?page=0&size=10`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
                logout();
                return;
            }
            throw new Error('Failed to load transactions');
        }
        
        const data = await response.json();
        const transactionsList = document.getElementById('transactionsList');
        
        if (!data.content || data.content.length === 0) {
            transactionsList.innerHTML = '<p class="text-muted">No transactions yet</p>';
            return;
        }

        transactionsList.innerHTML = data.content.map((tx, index) => {
            const orderId = extractRazorpayOrderId(tx);
            const detailId = `tx-details-${index}`;
            const proofId = `tx-proof-${index}`;
            return `
                <div class="transaction-item" data-index="${index}">
                    <div class="transaction-summary" onclick="toggleTransactionDetails(${index})">
                        <div class="transaction-info">
                            <div class="transaction-type">
                                <i class="fas fa-${getTransactionIcon(tx.type)}"></i>
                                ${formatTransactionType(tx.type)}
                                <i class="fas fa-chevron-down transaction-expand-icon"></i>
                            </div>
                            <div class="transaction-date">${new Date(tx.createdAt).toLocaleString()}</div>
                        </div>
                        <div class="transaction-amount ${getAmountClass(tx.type)}">
                            ${getAmountSign(tx.type)}₹${(parseAmount(tx.amount) || 0).toFixed(2)}
                        </div>
                    </div>
                    <div id="${detailId}" class="transaction-details">
                        <div class="transaction-details-grid">
                            <div><span class="tx-label">Txn ID:</span>${tx.transactionId || '-'}</div>
                            <div><span class="tx-label">Type:</span>${tx.type || '-'}</div>
                            <div><span class="tx-label">Status:</span>${tx.status || '-'}</div>
                            <div><span class="tx-label">Balance After:</span>₹${(parseAmount(tx.balanceAfter) || 0).toFixed(2)}</div>
                        </div>
                        <div><span class="tx-label">Description:</span>${tx.description || '-'}</div>
                        <div id="${proofId}" class="razorpay-proof">
                            <h6>Razorpay Proof</h6>
                            ${orderId
                                ? `<div class="proof-muted">Loading order ${orderId}...</div>`
                                : '<div class="proof-muted">No linked Razorpay order found for this transaction.</div>'}
                        </div>
                    </div>
                </div>
            `;
        }).join('');

        window.latestTransactions = data.content;
    } catch (err) {
        console.error('Transaction load error:', err);
    }
}

// Handle Topup
async function handleTopup(e) {
    e.preventDefault();
    const amount = document.getElementById('topupAmount').value;
    const verified = document.getElementById('topupVerify').checked;
    const idempotencyKey = document.getElementById('topupKey').value || null;
    const demoSkipPayment = document.getElementById('topupDemoSkipPayment').checked;

    if (!isValidAmount(amount)) {
        showMessage('topupError', 'Enter a valid amount greater than 0 with up to 2 decimals.', true);
        return;
    }
    if (!verified) {
        showMessage('topupError', 'Please confirm verification before topup.', true);
        return;
    }

    try {
        ensureAuthenticated();
        const createOrderResponse = await fetch(`${API_BASE_URL}/wallet/payment/create-order`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ amount: parseFloat(amount), description: 'Wallet Top-up', idempotencyKey })
        });

        if (!createOrderResponse.ok) {
            await handleApiError(createOrderResponse, 'Failed to create Razorpay order');
        }

        const orderData = await createOrderResponse.json();
        if (demoSkipPayment) {
            await creditWalletAfterVerifiedPayment(parseAmount(amount), idempotencyKey, orderData.orderId);
            showMessage('topupSuccess', `Demo mode: Razorpay order created (${orderData.orderId}) and ₹${parseAmount(amount).toFixed(2)} added to wallet without popup.`);
            document.getElementById('formTopup').reset();
            setTimeout(() => {
                bootstrap.Modal.getInstance(document.getElementById('topupModal')).hide();
            }, 1500);
            loadBalance();
            loadTransactions();
            return;
        }

        await openRazorpayCheckout(orderData, parseAmount(amount), idempotencyKey);
    } catch (err) {
        showMessage('topupError', 'Error: ' + err.message, true);
    }
}

async function creditWalletAfterVerifiedPayment(amountInRupees, idempotencyKey, razorpayOrderId) {
    const topupResponse = await fetch(`${API_BASE_URL}/wallet/topup`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
            ...(idempotencyKey && { 'Idempotency-Key': idempotencyKey })
        },
        body: JSON.stringify({
            amount: amountInRupees,
            idempotencyKey,
            razorpayOrderId
        })
    });

    if (!topupResponse.ok) {
        await handleApiError(topupResponse, 'Wallet credit failed after payment verification');
    }
}

async function openRazorpayCheckout(orderData, amountInRupees, idempotencyKey) {
    if (!window.Razorpay) {
        throw new Error('Razorpay checkout script is not loaded');
    }

    const amountInPaise = Math.round(amountInRupees * 100);
    const options = {
        key: orderData.key,
        amount: amountInPaise,
        currency: orderData.currency || 'INR',
        name: 'Juspay Wallet',
        description: orderData.description || 'Wallet Top-up',
        order_id: orderData.orderId,
        prefill: {
            name: currentUser?.fullName || '',
            email: orderData.email || currentUser?.email || '',
            contact: orderData.phoneNumber || currentUser?.phoneNumber || ''
        },
        theme: {
            color: '#6C3CE3'
        },
        handler: async function (response) {
            try {
                const verificationResponse = await fetch(`${API_BASE_URL}/wallet/payment/verify`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${authToken}`
                    },
                    body: JSON.stringify({
                        paymentId: response.razorpay_payment_id,
                        orderId: response.razorpay_order_id,
                        signature: response.razorpay_signature
                    })
                });

                if (!verificationResponse.ok) {
                    await handleApiError(verificationResponse, 'Payment verification failed');
                }

                await creditWalletAfterVerifiedPayment(amountInRupees, idempotencyKey, response.razorpay_order_id);

                showMessage('topupSuccess', `Payment verified and ₹${amountInRupees.toFixed(2)} added to wallet.`);
                document.getElementById('formTopup').reset();
                setTimeout(() => {
                    bootstrap.Modal.getInstance(document.getElementById('topupModal')).hide();
                }, 1500);

                loadBalance();
                loadTransactions();
            } catch (err) {
                showMessage('topupError', 'Error: ' + err.message, true);
            }
        },
        modal: {
            ondismiss: function () {
                showMessage('topupError', 'Payment window closed before completion.', true);
            }
        }
    };

    const rzp = new window.Razorpay(options);
    rzp.on('payment.failed', function (response) {
        const reason = response?.error?.description || 'Payment failed';
        showMessage('topupError', `Razorpay error: ${reason}`, true);
    });
    rzp.open();
}

// Handle Withdraw
async function handleWithdraw(e) {
    e.preventDefault();
    const amount = document.getElementById('withdrawAmount').value;
    const verified = document.getElementById('withdrawVerify').checked;
    const idempotencyKey = document.getElementById('withdrawKey').value || null;

    if (!isValidAmount(amount)) {
        showMessage('withdrawError', 'Enter a valid amount greater than 0 with up to 2 decimals.', true);
        return;
    }
    if (!verified) {
        showMessage('withdrawError', 'Please confirm verification before withdrawal.', true);
        return;
    }

    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/wallet/withdraw`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`,
                ...(idempotencyKey && { 'Idempotency-Key': idempotencyKey })
            },
            body: JSON.stringify({ amount: parseFloat(amount), idempotencyKey })
        });

        if (!response.ok) {
            await handleApiError(response, 'Withdrawal failed');
        }

        showMessage('withdrawSuccess', `Successfully withdrawn ₹${amount}`);
        document.getElementById('formWithdraw').reset();
        setTimeout(() => {
            bootstrap.Modal.getInstance(document.getElementById('withdrawModal')).hide();
        }, 2000);
        
        loadBalance();
        loadTransactions();
    } catch (err) {
        showMessage('withdrawError', 'Error: ' + err.message, true);
    }
}

// Handle Transfer
async function handleTransfer(e) {
    e.preventDefault();
    const recipientIdentifier = document.getElementById('transferIdentifier').value.trim();
    const amount = document.getElementById('transferAmount').value;
    const verified = document.getElementById('transferVerify').checked;
    const idempotencyKey = document.getElementById('transferKey').value || null;

    if (!recipientIdentifier) {
        showMessage('transferError', 'Enter recipient email or phone.', true);
        return;
    }
    if (!isValidAmount(amount)) {
        showMessage('transferError', 'Enter a valid amount greater than 0 with up to 2 decimals.', true);
        return;
    }
    if (!verified) {
        showMessage('transferError', 'Please confirm recipient and amount before transfer.', true);
        return;
    }

    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/wallet/transfer`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`,
                ...(idempotencyKey && { 'Idempotency-Key': idempotencyKey })
            },
            body: JSON.stringify({ recipientIdentifier, amount: parseFloat(amount), idempotencyKey })
        });

        if (!response.ok) {
            await handleApiError(response, 'Transfer failed');
        }

        showMessage('transferSuccess', `Successfully transferred ₹${amount} to ${recipientIdentifier}`);
        document.getElementById('formTransfer').reset();
        setTimeout(() => {
            bootstrap.Modal.getInstance(document.getElementById('transferModal')).hide();
        }, 2000);
        
        loadBalance();
        loadTransactions();
    } catch (err) {
        showMessage('transferError', 'Error: ' + err.message, true);
    }
}

// Logout
function logout() {
    authToken = null;
    currentUser = null;
    localStorage.removeItem('authToken');
    localStorage.removeItem('currentUser');
    showAuth();
    document.getElementById('loginForm').style.display = 'block';
    document.getElementById('registerForm').style.display = 'none';
    document.getElementById('formLogin').reset();
    document.getElementById('formRegister').reset();
}

// Utility Functions
function showMessage(elementId, message, isError = false) {
    const el = document.getElementById(elementId);
    if (!message) {
        el.style.display = 'none';
        return;
    }
    el.textContent = message;
    el.style.display = 'block';
    
    if (!isError) {
        setTimeout(() => el.style.display = 'none', 5000);
    }
}

function formatTransactionType(type) {
    const types = {
        'TOPUP': 'Added Money',
        'WITHDRAWAL': 'Withdrawn',
        'TRANSFER': 'Sent',
        'RECEIVED': 'Received'
    };
    return types[type] || type;
}

function getTransactionIcon(type) {
    const icons = {
        'TOPUP': 'plus-circle',
        'WITHDRAWAL': 'minus-circle',
        'TRANSFER': 'arrow-right-long',
        'RECEIVED': 'arrow-left-long'
    };
    return icons[type] || 'exchange-alt';
}

function getAmountClass(type) {
    return (type === 'TOPUP' || type === 'RECEIVED') ? 'amount-positive' : 'amount-negative';
}

function getAmountSign(type) {
    return (type === 'TOPUP' || type === 'RECEIVED') ? '+' : '-';
}

function extractRazorpayOrderId(tx) {
    if (!tx || !tx.description) return null;
    const match = tx.description.match(/order_[A-Za-z0-9]+/);
    return match ? match[0] : null;
}

async function toggleTransactionDetails(index) {
    const tx = (window.latestTransactions || [])[index];
    const item = document.querySelector(`.transaction-item[data-index="${index}"]`);
    if (!item || !tx) return;

    const expanding = !item.classList.contains('expanded');
    item.classList.toggle('expanded');
    if (!expanding) return;

    const orderId = extractRazorpayOrderId(tx);
    if (!orderId) return;

    const proofEl = document.getElementById(`tx-proof-${index}`);
    proofEl.innerHTML = `<h6>Razorpay Proof</h6><div class="proof-muted">Loading order ${orderId}...</div>`;

    try {
        ensureAuthenticated();
        const response = await fetch(`${API_BASE_URL}/wallet/payment/order/${orderId}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (!response.ok) {
            await handleApiError(response, 'Failed to fetch Razorpay order details');
        }

        const details = await response.json();
        proofEl.innerHTML = `
            <h6>Razorpay Proof</h6>
            <div class="transaction-details-grid">
                <div><span class="tx-label">Order ID:</span>${details.orderId || '-'}</div>
                <div><span class="tx-label">Amount (paise):</span>${details.amount ?? '-'}</div>
                <div><span class="tx-label">Currency:</span>${details.currency || '-'}</div>
                <div><span class="tx-label">Status:</span>${details.status || '-'}</div>
                <div><span class="tx-label">Receipt:</span>${details.receipt || '-'}</div>
                <div><span class="tx-label">Created:</span>${details.createdAt || '-'}</div>
            </div>
        `;
    } catch (err) {
        proofEl.innerHTML = `<h6>Razorpay Proof</h6><div class="proof-muted">Could not fetch Razorpay order details: ${err.message}</div>`;
    }
}
