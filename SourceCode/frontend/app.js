import { auth, API_BASE_URL } from './firebase-config.js';
import {
    createUserWithEmailAndPassword,
    signInWithEmailAndPassword,
    signOut,
    onAuthStateChanged
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js";

// Uygulama genelindeki aktif kullanıcı ve seçili ürün bilgisi
let currentFirebaseUser = null;
let currentDbUser = null;
let selectedProductIdForQuestions = null;

// --- YARDIMCI FONKSİYONLAR ---

// Ekranda üstte başarı veya hata mesajı gösterir
function showToast(message, type = 'success') {
    const toast = document.getElementById('toastMessage');
    toast.textContent = message;
    toast.className = `toast ${type}`;
    setTimeout(() => toast.classList.add('hidden'), 4500);
}

// Backend REST API isteklerini tek merkezden yöneten fonksiyon
async function apiRequest(endpoint, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };

    // Kullanıcı giriş yaptıysa Firebase Token'ını Authorization başlığına ekle
    if (currentFirebaseUser) {
        const token = await currentFirebaseUser.getIdToken();
        headers['Authorization'] = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, { ...options, headers });

    if (response.status === 204) return null;

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        throw new Error((data && data.message) || `İşlem başarısız (Hata Kodu: ${response.status})`);
    }
    return data;
}

// Sekmeler arası geçiş (Mağaza, Siparişlerim, Destek, Admin)
function switchTab(tabId) {
    document.querySelectorAll('main > section').forEach(sec => sec.classList.add('hidden'));
    document.getElementById(tabId).classList.remove('hidden');

    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.tab === tabId);
    });

    if (tabId === 'storeSection') loadProducts();
    if (tabId === 'ordersSection') loadMyOrders();
    if (tabId === 'supportSection') loadMySupportMessages();
    if (tabId === 'adminSection') loadAdminPanel();
}

// --- OTURUM VE KULLANICI YÖNETİMİ ---

onAuthStateChanged(auth, async (user) => {
    currentFirebaseUser = user;

    if (user) {
        try {
            currentDbUser = await apiRequest('/users/me');
            updateNavbarForUser();
        } catch (err) {
            showToast("Kullanıcı bilgisi alınamadı: " + err.message, 'error');
        }
    } else {
        currentDbUser = null;
        updateNavbarForGuest();
    }
    loadProducts();
});

function updateNavbarForUser() {
    document.getElementById('userEmailText').textContent = currentDbUser.email;
    const badge = document.getElementById('userRoleBadge');
    badge.textContent = currentDbUser.role;
    badge.classList.remove('hidden');
    badge.classList.toggle('admin', currentDbUser.role === 'ADMIN');

    document.getElementById('openAuthModalBtn').classList.add('hidden');
    document.getElementById('logoutBtn').classList.remove('hidden');
    document.getElementById('ordersNavBtn').classList.remove('hidden');
    document.getElementById('supportNavBtn').classList.remove('hidden');

    // Sadece rolü ADMIN olan kullanıcılara Admin Paneli sekmesini aç
    if (currentDbUser.role === 'ADMIN') {
        document.getElementById('adminNavBtn').classList.remove('hidden');
    } else {
        document.getElementById('adminNavBtn').classList.add('hidden');
    }
}

function updateNavbarForGuest() {
    document.getElementById('userEmailText').textContent = 'Misafir Kullanıcı';
    document.getElementById('userRoleBadge').classList.add('hidden');
    document.getElementById('openAuthModalBtn').classList.remove('hidden');
    document.getElementById('logoutBtn').classList.add('hidden');
    document.getElementById('ordersNavBtn').classList.add('hidden');
    document.getElementById('supportNavBtn').classList.add('hidden');
    document.getElementById('adminNavBtn').classList.add('hidden');
    switchTab('storeSection');
}

// --- MAĞAZA VE SATIN ALMA ---

async function loadProducts(category = '') {
    const listDiv = document.getElementById('productList');
    listDiv.innerHTML = '<p>Ürünler yükleniyor...</p>';

    try {
        const query = category ? `?category=${encodeURIComponent(category)}` : '';
        const products = await apiRequest(`/products${query}`);

        if (products.length === 0) {
            listDiv.innerHTML = '<p>Bu kategoride henüz ürün bulunmuyor.</p>';
            return;
        }

        listDiv.innerHTML = products.map(p => `
            <div class="card">
                <div>
                    <img class="product-img" src="${p.imageUrl || 'https://placehold.co/400x200/0f172a/38bdf8?text=E-PIN'}" alt="${p.name}">
                    <div class="category-tag">${p.category}</div>
                    <h3 class="product-title">${p.name}</h3>
                    <p class="product-desc">${p.description}</p>
                </div>
                <div>
                    <div class="product-meta">
                        <span class="price">${p.price.toFixed(2)} TL</span>
                        <span>Stok: <strong>${p.stockQuantity}</strong></span>
                    </div>
                    <div class="card-actions">
                        <button class="btn btn-primary" data-action="buy" data-id="${p.id}" ${p.stockQuantity <= 0 ? 'disabled' : ''}>
                            ${p.stockQuantity > 0 ? 'Satın Al' : 'Tükendi'}
                        </button>
                        <button class="btn btn-secondary" data-action="questions" data-id="${p.id}" data-name="${p.name}" data-desc="${p.description}">
                            Sorular
                        </button>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (err) {
        listDiv.innerHTML = `<p>Hata: ${err.message}</p>`;
    }
}

async function buyProduct(productId) {
    if (!currentDbUser) {
        document.getElementById('authModal').classList.remove('hidden');
        showToast('Satın alma işlemi için önce giriş yapmalısınız.', 'error');
        return;
    }

    try {
        const order = await apiRequest('/orders', {
            method: 'POST',
            body: JSON.stringify({ productId: Number(productId), quantity: 1 })
        });
        showToast(`Satın alma başarılı! E-Pin Kodunuz: ${order.epinCode}`, 'success');
        loadProducts();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// --- SİPARİŞLERİM ---

async function loadMyOrders() {
    const container = document.getElementById('ordersList');
    try {
        const orders = await apiRequest('/orders/my');
        if (orders.length === 0) {
            container.innerHTML = '<p>Henüz bir siparişiniz bulunmuyor.</p>';
            return;
        }
        container.innerHTML = orders.map(o => `
            <div class="list-item">
                <strong>${o.product.name}</strong> (${o.quantity} Adet) - <strong>${o.totalPrice.toFixed(2)} TL</strong>
                <div style="font-size: 12px; color: #94a3b8;">Tarih: ${new Date(o.purchaseDate).toLocaleString('tr-TR')}</div>
                <div class="epin-box">KOD: ${o.epinCode}</div>
            </div>
        `).join('');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// --- ÜRÜN SORU-CEVAP MODALI ---

async function openQuestionsModal(productId, name, desc) {
    selectedProductIdForQuestions = productId;
    document.getElementById('modalProductTitle').textContent = name;
    document.getElementById('modalProductDesc').textContent = desc;
    document.getElementById('questionModal').classList.remove('hidden');

    // Giriş yapmış kullanıcı soru sorabilir
    const askForm = document.getElementById('askQuestionForm');
    askForm.classList.toggle('hidden', !currentDbUser);

    await loadProductQuestions(productId);
}

async function loadProductQuestions(productId) {
    const list = document.getElementById('modalQuestionsList');
    const questions = await apiRequest(`/questions/product/${productId}`);

    if (questions.length === 0) {
        list.innerHTML = '<p style="color: #94a3b8; font-size: 13px;">Bu ürün için henüz soru sorulmamış.</p>';
        return;
    }

    const isAdmin = currentDbUser && currentDbUser.role === 'ADMIN';

    list.innerHTML = questions.map(q => `
        <div class="list-item">
            <div style="font-size: 12px; color: #38bdf8;">${q.user.email} sordu:</div>
            <p style="margin-top: 4px;">${q.questionText}</p>
            ${q.answerText
                ? `<div class="reply-box"><strong>Satıcı Yanıtı:</strong> ${q.answerText}</div>`
                : isAdmin
                    ? `<div style="margin-top: 8px; display: flex; gap: 6px;">
                           <input type="text" id="qReply-${q.id}" placeholder="Yanıtınızı yazın..." style="margin:0;">
                           <button class="btn btn-success" data-action="answerQuestion" data-id="${q.id}">Yanıtla</button>
                       </div>`
                    : `<div style="font-size: 12px; color: #94a3b8; margin-top: 6px;">Henüz yanıtlanmadı.</div>`
            }
        </div>
    `).join('');
}

// --- DESTEK TALEPLERİ ---

async function loadMySupportMessages() {
    const container = document.getElementById('mySupportList');
    const messages = await apiRequest('/support/my');

    if (messages.length === 0) {
        container.innerHTML = '<p>Henüz destek talebiniz yok.</p>';
        return;
    }

    container.innerHTML = messages.map(m => `
        <div class="list-item">
            <strong>${m.subject}</strong>
            <p style="margin-top: 4px; font-size: 14px;">${m.messageText}</p>
            ${m.adminReply
                ? `<div class="reply-box"><strong>Destek Ekibi Yanıtı:</strong> ${m.adminReply}</div>`
                : `<div style="font-size: 12px; color: #fbbf24; margin-top: 6px;">Durum: Yanıt bekleniyor</div>`
            }
        </div>
    `).join('');
}

// --- ADMIN PANELİ ---

async function loadAdminPanel() {
    // 1. Ürün ve Stok Listesi
    const products = await apiRequest('/products');
    document.getElementById('adminProductList').innerHTML = products.map(p => `
        <div class="list-item" style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px;">
            <div>
                <strong>${p.name}</strong> (${p.category}) — ${p.price.toFixed(2)} TL | Mevcut Stok: <strong>${p.stockQuantity}</strong>
            </div>
            <div style="display: flex; gap: 8px; align-items: center;">
                <input type="number" id="stockInput-${p.id}" value="${p.stockQuantity}" style="width: 80px; margin: 0;">
                <button class="btn btn-primary" data-action="updateStock" data-id="${p.id}">Stok Güncelle</button>
                <button class="btn btn-danger" data-action="deleteProduct" data-id="${p.id}">Sil</button>
            </div>
        </div>
    `).join('');

    // 2. Tüm Destek Talepleri
    const messages = await apiRequest('/support');
    document.getElementById('adminSupportList').innerHTML = messages.length === 0
        ? '<p>Gelen destek talebi yok.</p>'
        : messages.map(m => `
            <div class="list-item">
                <div style="font-size: 12px; color: #38bdf8;">Gönderen: ${m.user.email}</div>
                <strong>${m.subject}</strong>
                <p style="font-size: 13px; margin: 4px 0;">${m.messageText}</p>
                ${m.adminReply
                    ? `<div class="reply-box"><strong>Verilen Yanıt:</strong> ${m.adminReply}</div>`
                    : `<div style="display: flex; gap: 6px; margin-top: 6px;">
                           <input type="text" id="sReply-${m.id}" placeholder="Destek yanıtı..." style="margin: 0;">
                           <button class="btn btn-success" data-action="replySupport" data-id="${m.id}">Gönder</button>
                       </div>`
                }
            </div>
        `).join('');
}

// --- OLAY DİNLEYİCİLERİ (EVENT LISTENERS) ---

// Üst menü sekmeleri
document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', () => switchTab(btn.dataset.tab));
});

// Kategori filtreleri
document.getElementById('categoryFilters').addEventListener('click', (e) => {
    if (!e.target.classList.contains('filter-btn')) return;
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
    e.target.classList.add('active');
    loadProducts(e.target.dataset.category);
});

// Giriş / Kayıt / Çıkış işlemleri
document.getElementById('openAuthModalBtn').addEventListener('click', () => {
    document.getElementById('authModal').classList.remove('hidden');
});
document.getElementById('closeAuthModalBtn').addEventListener('click', () => {
    document.getElementById('authModal').classList.add('hidden');
});
document.getElementById('closeQuestionModalBtn').addEventListener('click', () => {
    document.getElementById('questionModal').classList.add('hidden');
});

document.getElementById('registerBtn').addEventListener('click', async () => {
    try {
        const email = document.getElementById('authEmail').value;
        const pass = document.getElementById('authPassword').value;
        await createUserWithEmailAndPassword(auth, email, pass);
        document.getElementById('authModal').classList.add('hidden');
        showToast('Kayıt ve giriş başarılı!');
    } catch (err) {
        showToast(err.message, 'error');
    }
});

document.getElementById('loginBtn').addEventListener('click', async () => {
    try {
        const email = document.getElementById('authEmail').value;
        const pass = document.getElementById('authPassword').value;
        await signInWithEmailAndPassword(auth, email, pass);
        document.getElementById('authModal').classList.add('hidden');
        showToast('Giriş başarılı!');
    } catch (err) {
        showToast(err.message, 'error');
    }
});

document.getElementById('logoutBtn').addEventListener('click', async () => {
    await signOut(auth);
    showToast('Çıkış yapıldı.');
});

// Dinamik oluşturulan butonların tıklamaları
document.body.addEventListener('click', async (e) => {
    const action = e.target.dataset.action;
    const id = e.target.dataset.id;
    if (!action) return;

    try {
        if (action === 'buy') {
            await buyProduct(id);
        } else if (action === 'questions') {
            await openQuestionsModal(id, e.target.dataset.name, e.target.dataset.desc);
        } else if (action === 'answerQuestion') {
            const replyText = document.getElementById(`qReply-${id}`).value;
            await apiRequest(`/questions/${id}/answer`, {
                method: 'PUT',
                body: JSON.stringify({ replyText })
            });
            showToast('Soru yanıtlandı.');
            await loadProductQuestions(selectedProductIdForQuestions);
        } else if (action === 'updateStock') {
            const newStock = Number(document.getElementById(`stockInput-${id}`).value);
            await apiRequest(`/products/${id}/stock`, {
                method: 'PATCH',
                body: JSON.stringify({ stockQuantity: newStock })
            });
            showToast('Stok güncellendi.');
            await loadAdminPanel();
        } else if (action === 'deleteProduct') {
            await apiRequest(`/products/${id}`, { method: 'DELETE' });
            showToast('Ürün silindi.');
            await loadAdminPanel();
        } else if (action === 'replySupport') {
            const replyText = document.getElementById(`sReply-${id}`).value;
            await apiRequest(`/support/${id}/reply`, {
                method: 'PUT',
                body: JSON.stringify({ replyText })
            });
            showToast('Destek mesajı yanıtlandı.');
            await loadAdminPanel();
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// Form gönderimleri
document.getElementById('askQuestionForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const questionText = document.getElementById('questionInput').value;
        await apiRequest('/questions', {
            method: 'POST',
            body: JSON.stringify({ productId: Number(selectedProductIdForQuestions), questionText })
        });
        document.getElementById('questionInput').value = '';
        showToast('Sorunuz iletildi.');
        await loadProductQuestions(selectedProductIdForQuestions);
    } catch (err) {
        showToast(err.message, 'error');
    }
});

document.getElementById('supportForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const subject = document.getElementById('supportSubject').value;
        const messageText = document.getElementById('supportText').value;
        await apiRequest('/support', {
            method: 'POST',
            body: JSON.stringify({ subject, messageText })
        });
        e.target.reset();
        showToast('Destek talebiniz oluşturuldu.');
        await loadMySupportMessages();
    } catch (err) {
        showToast(err.message, 'error');
    }
});

document.getElementById('addProductForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const payload = {
            name: document.getElementById('prodName').value,
            category: document.getElementById('prodCategory').value,
            price: Number(document.getElementById('prodPrice').value),
            stockQuantity: Number(document.getElementById('prodStock').value),
            imageUrl: document.getElementById('prodImage').value || null,
            description: document.getElementById('prodDesc').value
        };
        await apiRequest('/products', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        e.target.reset();
        showToast('Yeni ürün mağazaya eklendi!');
        await loadAdminPanel();
    } catch (err) {
        showToast(err.message, 'error');
    }
});