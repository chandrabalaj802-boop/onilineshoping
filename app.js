/**
 * ShopWise AI - Frontend Application Controller
 * Handles product browsing, category filtering, search,
 * AI rule-based recommendation calculations, shopping cart operations,
 * stock validation, checkout address and payment processing, and order confirmation.
 *
 * Connects directly to Java HTTP server REST API endpoints (/api/...)
 * with automatic fallback to client-side logic for offline or file:// usage.
 */

// Global State
const state = {
    products: [],
    cart: [], // items: { product, quantity }
    activeCategory: 'all',
    searchQuery: '',
    sortBy: 'featured',
    isBackendOnline: false
};

// Fallback Catalog Data (Mirrors Main.java exactly)
const FALLBACK_CATALOG = [
    {
        id: 1, name: "Laptop Pro 15", category: "Electronics", price: 55000, stock: 5,
        purposeTags: "study,office,programming,engineering", preferenceTags: "lightweight,fast,premium",
        description: "High-performance 15-inch laptop featuring Intel Core i7, 16GB RAM, and 512GB NVMe SSD.",
        rating: 4.8, imageUrl: "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 2, name: "Budget Laptop 14", category: "Electronics", price: 32000, stock: 8,
        purposeTags: "study,office,browsing,remote work", preferenceTags: "budget,lightweight,reliable",
        description: "Affordable and efficient laptop ideal for college coursework, online classes, and daily productivity.",
        rating: 4.4, imageUrl: "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 3, name: "Ultra HD 4K Smart TV 43-inch", category: "Electronics", price: 28000, stock: 4,
        purposeTags: "entertainment,home,gaming,movies", preferenceTags: "large-screen,premium,hdr",
        description: "Stunning 43-inch 4K HDR display with built-in streaming apps and immersive Dolby Audio.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 4, name: "Wireless Noise-Canceling Headphones", category: "Electronics", price: 4999, stock: 15,
        purposeTags: "music,study,office,travel,commute", preferenceTags: "wireless,comfortable,noise-canceling",
        description: "Over-ear active noise-canceling headphones with 40-hour battery life and deep bass tuning.",
        rating: 4.7, imageUrl: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 5, name: "True Wireless Earbuds Pro", category: "Gadgets", price: 2499, stock: 22,
        purposeTags: "music,travel,gym,running,calls", preferenceTags: "compact,wireless,budget,waterproof",
        description: "Sleek wireless earbuds with touch controls, instant pairing, and IPX5 sweat resistance.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 6, name: "Smart Fitness Band 8", category: "Gadgets", price: 1999, stock: 18,
        purposeTags: "fitness,gym,health,running,sports", preferenceTags: "lightweight,waterproof,budget,durable",
        description: "Monitors heart rate, SpO2, sleep stages, and 30+ workout modes with a crisp AMOLED display.",
        rating: 4.5, imageUrl: "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 7, name: "Smartwatch Active GPS", category: "Gadgets", price: 4499, stock: 12,
        purposeTags: "fitness,health,travel,outdoor,commute", preferenceTags: "premium,durable,gps,waterproof",
        description: "Rugged GPS smartwatch with Bluetooth calling, animated workouts, and 14-day battery life.",
        rating: 4.7, imageUrl: "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 8, name: "Fast Charging Power Bank 20000mAh", category: "Gadgets", price: 1499, stock: 30,
        purposeTags: "travel,office,emergency,commute", preferenceTags: "compact,budget,durable,fast-charging",
        description: "Triple output high-capacity power bank with 22.5W two-way fast charging for phones and tablets.",
        rating: 4.5, imageUrl: "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 9, name: "Comfort Athletic Sneakers", category: "Fashion", price: 1899, stock: 16,
        purposeTags: "casual,gym,running,college,sports", preferenceTags: "comfortable,durable,breathable,lightweight",
        description: "Lightweight cushioned running sneakers engineered with breathable mesh upper and memory foam soles.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 10, name: "Classic Formal Oxford Shirt", category: "Fashion", price: 899, stock: 25,
        purposeTags: "office,formal,interview,presentation", preferenceTags: "premium,comfortable,cotton,wrinkle-free",
        description: "100% premium combed cotton slim-fit shirt with wrinkle-resistant finish for professional elegance.",
        rating: 4.4, imageUrl: "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 11, name: "Vintage Denim Jacket", category: "Fashion", price: 2199, stock: 10,
        purposeTags: "casual,winter,outing,party,college", preferenceTags: "trendy,durable,stylish,cotton",
        description: "Timeless stonewashed denim jacket crafted with heavy-duty brass buttons and deep side pockets.",
        rating: 4.7, imageUrl: "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 12, name: "Everyday Cotton Polo T-Shirt", category: "Fashion", price: 599, stock: 35,
        purposeTags: "casual,daily wear,outing,summer", preferenceTags: "budget,comfortable,soft,breathable",
        description: "Breathable pique knit cotton polo t-shirt available in versatile solid tones for daily casual comfort.",
        rating: 4.3, imageUrl: "https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 13, name: "Ergonomic Study & Office Table", category: "Home", price: 3499, stock: 7,
        purposeTags: "study,office,work from home", preferenceTags: "durable,compact,wooden,sturdy",
        description: "Modern engineered wood study desk with integrated drawer storage and cable management grommet.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 14, name: "Eye-Care LED Desk Lamp", category: "Home", price: 699, stock: 20,
        purposeTags: "study,office,reading,night", preferenceTags: "budget,compact,energy-saving,flexible",
        description: "Touch-sensitive flicker-free desk lamp with 3 color temperatures and 5 brightness levels.",
        rating: 4.5, imageUrl: "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 15, name: "5-Tier Wooden Bookshelf", category: "Home", price: 2799, stock: 6,
        purposeTags: "study,home,organization,decor", preferenceTags: "durable,spacious,wooden",
        description: "Vertical multi-shelf display organizer crafted from high-strength particle board.",
        rating: 4.4, imageUrl: "https://images.unsplash.com/photo-1594671581654-2785a5cf34d2?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 16, name: "Rapid Boil Electric Kettle 1.8L", category: "Kitchen", price: 1199, stock: 18,
        purposeTags: "cooking,hostel,coffee,tea,quick", preferenceTags: "compact,budget,fast,stainless-steel",
        description: "1500W stainless steel kettle with automatic shut-off and boil-dry protection.",
        rating: 4.7, imageUrl: "https://images.unsplash.com/photo-1588854337236-6889d631faa8?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 17, name: "Heavy-Duty Mixer Grinder 750W", category: "Kitchen", price: 2599, stock: 10,
        purposeTags: "cooking,home,daily,grinding", preferenceTags: "durable,premium,powerful",
        description: "High-torque 750W copper motor with 3 stainless steel jars for dry and wet culinary grinding.",
        rating: 4.5, imageUrl: "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 18, name: "Granite Non-Stick Cookware Set (3 Pcs)", category: "Kitchen", price: 1899, stock: 14,
        purposeTags: "cooking,home,healthy,diet", preferenceTags: "durable,budget,non-stick,easy-clean",
        description: "PFOA-free 5-layer granite coating cookware set including frying pan, kadai with glass lid, and tawa.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1584990347449-399f69747d6e?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 19, name: "Waterproof College & Travel Backpack", category: "Essentials", price: 1299, stock: 20,
        purposeTags: "college,travel,study,office,commute", preferenceTags: "durable,budget,waterproof,spacious",
        description: "Multi-compartment backpack with padded 15.6-inch laptop sleeve and hidden anti-theft pocket.",
        rating: 4.7, imageUrl: "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 20, name: "Insulated Stainless Steel Water Bottle 1L", category: "Essentials", price: 399, stock: 35,
        purposeTags: "college,gym,travel,office,sports", preferenceTags: "compact,budget,durable,insulated",
        description: "Double-wall vacuum insulated flask keeping drinks cold for 24 hours or hot for 12 hours.",
        rating: 4.6, imageUrl: "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=500&auto=format&fit=crop&q=80"
    },
    {
        id: 21, name: "Windproof Automatic Travel Umbrella", category: "Essentials", price: 449, stock: 28,
        purposeTags: "travel,daily,rain,sun,commute", preferenceTags: "compact,budget,durable,windproof",
        description: "Compact folding umbrella with one-button auto open/close mechanism and Teflon water-repellent canopy.",
        rating: 4.4, imageUrl: "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop&q=80"
    }
];

// =============================================================================
// INITIALIZATION
// =============================================================================

document.addEventListener('DOMContentLoaded', async () => {
    initEventListeners();
    await loadProducts();
    renderProducts();
    updateCartUI();
});

// Load Products from Java Backend or Fallback
async function loadProducts() {
    try {
        const res = await fetch('/api/products');
        if (res.ok) {
            const data = await res.json();
            if (Array.isArray(data) && data.length > 0) {
                state.products = data;
                state.isBackendOnline = true;
                console.log('✅ Connected to Java Backend Server (REST API)');
                return;
            }
        }
    } catch (e) {
        console.warn('Java server not detected or running in file mode. Using local catalog.');
    }
    state.products = JSON.parse(JSON.stringify(FALLBACK_CATALOG));
}

// =============================================================================
// EVENT LISTENERS
// =============================================================================

function initEventListeners() {
    // Categories
    document.querySelectorAll('.category-card').forEach(card => {
        card.addEventListener('click', () => {
            document.querySelectorAll('.category-card').forEach(c => c.classList.remove('active'));
            card.classList.add('active');
            state.activeCategory = card.getAttribute('data-category');
            document.getElementById('catalog-subtitle').textContent =
                state.activeCategory === 'all' ? 'Displaying all products' : `Category: ${state.activeCategory}`;
            renderProducts();
        });
    });

    // Search
    const searchInput = document.getElementById('global-search-input');
    const clearBtn = document.getElementById('clear-search-btn');
    searchInput.addEventListener('input', (e) => {
        state.searchQuery = e.target.value.trim().toLowerCase();
        clearBtn.style.display = state.searchQuery ? 'block' : 'none';
        renderProducts();
    });
    clearBtn.addEventListener('click', () => {
        searchInput.value = '';
        state.searchQuery = '';
        clearBtn.style.display = 'none';
        renderProducts();
    });

    // Sorting
    document.getElementById('sort-select').addEventListener('change', (e) => {
        state.sortBy = e.target.value;
        renderProducts();
    });

    // Assistant Form Chips
    document.querySelectorAll('#budget-chips .chip-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.getElementById('assistant-budget').value = btn.getAttribute('data-val');
        });
    });

    document.querySelectorAll('#purpose-chips .chip-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const input = document.getElementById('assistant-purpose');
            const txt = btn.getAttribute('data-text');
            if (!input.value) {
                input.value = txt;
            } else if (!input.value.includes(txt)) {
                input.value += ', ' + txt;
            }
        });
    });

    document.querySelectorAll('#pref-chips .chip-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const input = document.getElementById('assistant-preference');
            const txt = btn.getAttribute('data-text');
            if (!input.value) {
                input.value = txt;
            } else if (!input.value.includes(txt)) {
                input.value += ', ' + txt;
            }
        });
    });

    // Assistant Submit & Reset
    document.getElementById('btn-run-assistant').addEventListener('click', runAssistant);
    document.getElementById('btn-reset-assistant').addEventListener('click', () => {
        document.getElementById('assistant-form').reset();
        document.getElementById('recommendations-list').innerHTML = `
            <div class="empty-state-card">
                <div class="empty-icon">🤖</div>
                <h4>Ready to assist you!</h4>
                <p>Fill in your budget and preferences on the left and click <strong>"Analyze & Calculate Match Scores"</strong> to let ShopWise AI rank products for you.</p>
            </div>
        `;
        document.getElementById('assistant-result-count').textContent = 'Run assistant to see matches';
    });

    // Cart Drawer Controls
    const openCartBtn = document.getElementById('open-cart-btn');
    const closeCartBtn = document.getElementById('close-cart-btn');
    const cartOverlay = document.getElementById('cart-overlay');
    const cartDrawer = document.getElementById('cart-drawer');

    const toggleCart = (open) => {
        if (open) {
            cartOverlay.classList.add('active');
            cartDrawer.classList.add('active');
        } else {
            cartOverlay.classList.remove('active');
            cartDrawer.classList.remove('active');
            document.getElementById('cart-validation-banner').style.display = 'none';
        }
    };

    openCartBtn.addEventListener('click', () => toggleCart(true));
    closeCartBtn.addEventListener('click', () => toggleCart(false));
    cartOverlay.addEventListener('click', () => toggleCart(false));

    // Clear Cart
    document.getElementById('btn-clear-cart').addEventListener('click', () => {
        if (state.cart.length === 0) return;
        state.cart = [];
        updateCartUI();
        showToast('Shopping cart cleared.', 'info');
    });

    // Proceed to Checkout Button
    document.getElementById('btn-proceed-checkout').addEventListener('click', handleProceedToCheckout);

    // Checkout Modal Controls
    const checkoutModal = document.getElementById('checkout-modal');
    const closeCheckoutBtn = document.getElementById('close-checkout-btn');
    closeCheckoutBtn.addEventListener('click', () => checkoutModal.classList.remove('active'));

    // Payment Tabs Switcher
    const paymentTabs = document.querySelectorAll('.payment-tab');
    paymentTabs.forEach(tab => {
        tab.addEventListener('click', () => {
            paymentTabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            const method = tab.querySelector('input').value;

            document.getElementById('upi-details-box').style.display = method === 'UPI' ? 'block' : 'none';
            document.getElementById('card-details-box').style.display = method === 'CARD' ? 'block' : 'none';
            document.getElementById('cod-details-box').style.display = method === 'COD' ? 'block' : 'none';
        });
    });

    // Checkout Form Submit
    document.getElementById('checkout-form').addEventListener('submit', handleCheckoutSubmit);

    // Order Success Modal Controls
    document.getElementById('btn-finish-shopping').addEventListener('click', () => {
        document.getElementById('order-success-modal').classList.remove('active');
    });
    document.getElementById('btn-print-receipt').addEventListener('click', () => {
        window.print();
    });

    // Product Details Modal Close
    document.getElementById('close-product-modal-btn').addEventListener('click', () => {
        document.getElementById('product-details-modal').classList.remove('active');
    });

    // OOP Info Modal Controls
    const oopModal = document.getElementById('oop-modal');
    document.getElementById('open-oop-btn').addEventListener('click', () => oopModal.classList.add('active'));
    document.getElementById('close-oop-modal-btn').addEventListener('click', () => oopModal.classList.remove('active'));

    // Modal background clicks
    document.querySelectorAll('.modal-overlay').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.classList.remove('active');
            }
        });
    });
}

// =============================================================================
// PRODUCT CATALOG RENDERING
// =============================================================================

function renderProducts() {
    const grid = document.getElementById('products-grid');
    grid.innerHTML = '';

    // Filter
    let filtered = state.products.filter(p => {
        const matchesCategory = state.activeCategory === 'all' || p.category.toLowerCase() === state.activeCategory.toLowerCase();
        const matchesQuery = !state.searchQuery ||
            p.name.toLowerCase().includes(state.searchQuery) ||
            p.category.toLowerCase().includes(state.searchQuery) ||
            p.description.toLowerCase().includes(state.searchQuery) ||
            p.purposeTags.toLowerCase().includes(state.searchQuery) ||
            p.preferenceTags.toLowerCase().includes(state.searchQuery);
        return matchesCategory && matchesQuery;
    });

    // Sort
    if (state.sortBy === 'price-low') {
        filtered.sort((a, b) => a.price - b.price);
    } else if (state.sortBy === 'price-high') {
        filtered.sort((a, b) => b.price - a.price);
    } else if (state.sortBy === 'rating') {
        filtered.sort((a, b) => b.rating - a.rating);
    }

    if (filtered.length === 0) {
        grid.innerHTML = `
            <div class="empty-state-card" style="grid-column: 1 / -1;">
                <div class="empty-icon">🔍</div>
                <h3>No products found</h3>
                <p>Try searching for another keyword or selecting a different category.</p>
            </div>
        `;
        return;
    }

    filtered.forEach(p => {
        const card = document.createElement('div');
        card.className = 'product-card';
        card.id = `product-card-${p.id}`;

        let stockClass = 'in-stock';
        let stockText = `${p.stock} in stock`;
        if (p.stock <= 0) {
            stockClass = 'out-of-stock';
            stockText = 'Out of Stock';
        } else if (p.stock <= 5) {
            stockClass = 'low-stock';
            stockText = `Only ${p.stock} left!`;
        }

        const tags = p.purposeTags ? p.purposeTags.split(',').slice(0, 2) : [];

        card.innerHTML = `
            <div class="product-image-wrap">
                <img src="${p.imageUrl}" alt="${p.name}" class="product-image" loading="lazy"
                     onerror="this.src='https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=500&auto=format&fit=crop&q=80';">
                <span class="stock-badge ${stockClass}">${stockText}</span>
                <span class="category-tag">${p.category}</span>
            </div>
            <div class="product-content">
                <h3 class="product-title">${p.name}</h3>
                <p class="product-desc">${p.description}</p>
                <div class="product-tags">
                    ${tags.map(t => `<span class="tag-pill">#${t.trim()}</span>`).join('')}
                    <span class="tag-pill">⭐ ${p.rating.toFixed(1)}</span>
                </div>
                <div class="product-footer">
                    <div class="price-box">
                        <span class="price-label">Price</span>
                        <span class="product-price">₹${p.price.toLocaleString('en-IN')}</span>
                    </div>
                    <div class="card-actions">
                        <button class="btn btn-secondary btn-sm" onclick="viewProductDetails(${p.id})">Details</button>
                        <button class="btn btn-primary btn-sm" onclick="addToCart(${p.id}, 1)" ${p.stock <= 0 ? 'disabled' : ''}>
                            ${p.stock <= 0 ? 'Sold Out' : 'Add to Cart +'}
                        </button>
                    </div>
                </div>
            </div>
        `;
        grid.appendChild(card);
    });
}

// View Product Details Modal
function viewProductDetails(id) {
    const p = state.products.find(x => x.id === id);
    if (!p) return;

    const modal = document.getElementById('product-details-modal');
    document.getElementById('modal-product-title').textContent = p.name;
    const content = document.getElementById('modal-product-content');

    content.innerHTML = `
        <img src="${p.imageUrl}" alt="${p.name}" class="modal-prod-img"
             onerror="this.src='https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=500&auto=format&fit=crop&q=80';">
        <div class="modal-prod-specs">
            <div><strong>Category:</strong> ${p.category}</div>
            <div><strong>Rating:</strong> ⭐ ${p.rating.toFixed(1)} / 5.0</div>
            <div><strong>Price:</strong> ₹${p.price.toLocaleString('en-IN')}</div>
            <div><strong>Stock Available:</strong> ${p.stock} units</div>
            <div style="grid-column: 1 / -1;"><strong>Purpose:</strong> ${p.purposeTags}</div>
            <div style="grid-column: 1 / -1;"><strong>Key Features:</strong> ${p.preferenceTags}</div>
        </div>
        <p style="font-size:0.92rem; color:var(--neutral-700);">${p.description}</p>
        <div style="display:flex; justify-content:flex-end; gap:1rem; align-items:center; margin-top:1rem;">
            <div style="display:flex; align-items:center; gap:0.5rem;">
                <label for="modal-qty"><strong>Qty:</strong></label>
                <input type="number" id="modal-qty" value="1" min="1" max="${p.stock}" style="width:70px; padding:0.4rem;" ${p.stock <= 0 ? 'disabled' : ''}>
            </div>
            <button class="btn btn-primary" onclick="addFromModal(${p.id})" ${p.stock <= 0 ? 'disabled' : ''}>
                ${p.stock <= 0 ? 'Out of Stock' : 'Add to Cart 🛒'}
            </button>
        </div>
    `;
    modal.classList.add('active');
}

function addFromModal(productId) {
    const qtyInput = document.getElementById('modal-qty');
    const qty = parseInt(qtyInput.value, 10) || 1;
    addToCart(productId, qty);
    document.getElementById('product-details-modal').classList.remove('active');
}

// =============================================================================
// 3, 4, 5, 6. PERSONAL SHOPPING ASSISTANT & AI MATCH SCORING
// =============================================================================

async function runAssistant() {
    const budgetVal = parseFloat(document.getElementById('assistant-budget').value) || 0;
    const categoryVal = document.getElementById('assistant-category').value.trim();
    const purposeVal = document.getElementById('assistant-purpose').value.trim();
    const prefVal = document.getElementById('assistant-preference').value.trim();

    let recommendations = [];

    // Attempt backend REST call if online
    if (state.isBackendOnline) {
        try {
            const res = await fetch('/api/recommend', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    budget: budgetVal,
                    category: categoryVal,
                    purpose: purposeVal,
                    preference: prefVal
                })
            });
            if (res.ok) {
                recommendations = await res.json();
            }
        } catch (e) {
            console.warn('Backend recommend failed, running client AI scoring:', e);
        }
    }

    // Fallback Client AI Rule Engine (Exact mirror of Java ShoppingAssistant)
    if (!recommendations || recommendations.length === 0) {
        recommendations = runLocalAssistant(budgetVal, categoryVal, purposeVal, prefVal);
    }

    renderRecommendations(recommendations);
}

// Local AI Rule Engine (Mirroring Java ShoppingAssistant.java)
function runLocalAssistant(budget, category, purpose, preference) {
    const targetCat = category ? category.toLowerCase() : '';
    const targetPurpose = purpose ? purpose.toLowerCase() : '';
    const targetPref = preference ? preference.toLowerCase() : '';

    const results = [];

    state.products.forEach(product => {
        let score = 0;

        // 1. Budget Match (up to 30 pts)
        if (budget <= 0) {
            score += 25;
        } else if (product.price <= budget) {
            score += 30;
        } else if (product.price <= budget * 1.15) {
            score += 15;
        } else if (product.price <= budget * 1.35) {
            score += 8;
        } else {
            score += 0;
        }

        // 2. Category Match (up to 25 pts)
        if (!targetCat || targetCat === 'all') {
            score += 20;
        } else if (product.category.toLowerCase() === targetCat) {
            score += 25;
        } else {
            score += 0;
        }

        // 3. Purpose Match (up to 25 pts)
        if (!targetPurpose) {
            score += 15;
        } else {
            const keywords = targetPurpose.split(/[,\s/]+/);
            let matches = 0;
            keywords.forEach(kw => {
                if (kw.length > 2 && (product.purposeTags.includes(kw) || product.description.toLowerCase().includes(kw) || product.name.toLowerCase().includes(kw))) {
                    matches++;
                }
            });
            if (matches >= 2) score += 25;
            else if (matches === 1) score += 18;
            else score += 5;
        }

        // 4. Preference Match (up to 20 pts)
        if (!targetPref) {
            score += 10;
        } else {
            const keywords = targetPref.split(/[,\s/]+/);
            let matches = 0;
            keywords.forEach(kw => {
                if (kw.length > 2 && (product.preferenceTags.includes(kw) || product.description.toLowerCase().includes(kw))) {
                    matches++;
                }
            });
            if (matches >= 2) score += 20;
            else if (matches === 1) score += 15;
            else score += 5;
        }

        if (product.stock <= 0) {
            score = Math.max(10, score - 30);
        }

        score = Math.max(0, Math.min(100, score));

        // Decision Logic (BUY / WAIT / DON'T BUY)
        let decision = '';
        let reason = '';
        if (score >= 80) {
            decision = 'BUY';
            if (budget > 0 && product.price <= budget) {
                reason = `High match (${score}%)! Within your ₹${budget.toLocaleString('en-IN')} budget and matches your ${targetPurpose || 'selected'} needs.`;
            } else {
                reason = `Strong match (${score}%)! Highly recommended for your ${targetPurpose || 'selected'} preferences.`;
            }
        } else if (score >= 50) {
            decision = 'WAIT';
            if (budget > 0 && product.price > budget) {
                const over = product.price - budget;
                reason = `Priced ₹${over.toLocaleString('en-IN')} over your budget. Consider waiting for a promotional deal or festival discount.`;
            } else {
                reason = `Decent match (${score}%), but only partially satisfies your specific purpose and preferences.`;
            }
        } else {
            decision = "DON'T BUY";
            if (budget > 0 && product.price > budget * 1.3) {
                reason = `Significantly exceeds your budget of ₹${budget.toLocaleString('en-IN')} (Cost: ₹${product.price.toLocaleString('en-IN')}). Not recommended.`;
            } else {
                reason = `Low match (${score}%) with your requested category, purpose, or preferences.`;
            }
        }

        // 6. Better Value Alternative Detection
        let alternative = null;
        let savings = 0;
        state.products.forEach(p => {
            if (p.id !== product.id && p.category.toLowerCase() === product.category.toLowerCase() && p.stock > 0) {
                if (p.price < product.price) {
                    if (!alternative || p.price < alternative.price) {
                        if (budget <= 0 || p.price <= budget || p.price <= product.price * 0.85) {
                            alternative = p;
                            savings = product.price - p.price;
                        }
                    }
                }
            }
        });

        results.push({
            product,
            matchScore: score,
            decision,
            reason,
            alternativeProduct: alternative,
            savings
        });
    });

    results.sort((a, b) => b.matchScore - a.matchScore);
    return results;
}

// Render Recommendations in UI
function renderRecommendations(recs) {
    const list = document.getElementById('recommendations-list');
    list.innerHTML = '';

    if (!recs || recs.length === 0) {
        list.innerHTML = `
            <div class="empty-state-card">
                <div class="empty-icon">⚠️</div>
                <h4>No matching products found</h4>
                <p>Try broadening your budget or clearing preferences to explore more items.</p>
            </div>
        `;
        document.getElementById('assistant-result-count').textContent = '0 matches';
        return;
    }

    const topRecs = recs.slice(0, 6);
    document.getElementById('assistant-result-count').textContent = `${topRecs.length} ranked matches`;

    topRecs.forEach(r => {
        const p = r.product;
        const card = document.createElement('div');
        card.className = 'rec-card';

        let scoreClass = 'score-mid';
        let decisionClass = 'decision-wait-banner';
        let decisionIcon = '⏳';

        if (r.matchScore >= 80) {
            scoreClass = 'score-high';
            decisionClass = 'decision-buy-banner';
            decisionIcon = '✅';
        } else if (r.matchScore < 50) {
            scoreClass = 'score-low';
            decisionClass = 'decision-dont-buy-banner';
            decisionIcon = '🚫';
        }

        let altHtml = '';
        if (r.alternativeProduct && r.savings > 0) {
            const alt = r.alternativeProduct;
            altHtml = `
                <div class="rec-alternative-banner">
                    <div class="alt-content">
                        <strong>💡 Recommended Alternative:</strong> ${alt.name} (₹${alt.price.toLocaleString('en-IN')})
                        <br><span class="alt-savings-badge">You can save ₹${r.savings.toLocaleString('en-IN')}!</span>
                    </div>
                    <button class="btn btn-secondary btn-sm" onclick="addToCart(${alt.id}, 1)">
                        Add Alternative 🛒
                    </button>
                </div>
            `;
        }

        card.innerHTML = `
            <div class="rec-top-row">
                <div class="rec-product-info">
                    <img src="${p.imageUrl}" alt="${p.name}" class="rec-thumb"
                         onerror="this.src='https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=500&auto=format&fit=crop&q=80';">
                    <div class="rec-meta">
                        <h4>${p.name}</h4>
                        <div class="rec-price-cat">
                            <span class="rec-price">₹${p.price.toLocaleString('en-IN')}</span>
                            <span class="tag-pill">${p.category}</span>
                            <span class="tag-pill">Stock: ${p.stock}</span>
                        </div>
                    </div>
                </div>
                <div class="rec-score-box">
                    <div class="rec-score-pill ${scoreClass}">
                        <span>${r.matchScore}%</span>
                        <span class="rec-score-label">MATCH</span>
                    </div>
                </div>
            </div>

            <div class="rec-decision-banner ${decisionClass}">
                <span style="font-size:1.1rem;">${decisionIcon}</span>
                <div>
                    <strong>AI Recommendation: [${r.decision}]</strong> — ${r.reason}
                </div>
            </div>

            ${altHtml}

            <div class="rec-actions">
                <button class="btn btn-secondary btn-sm" onclick="viewProductDetails(${p.id})">View Specs</button>
                <button class="btn btn-primary btn-sm" onclick="addToCart(${p.id}, 1)" ${p.stock <= 0 ? 'disabled' : ''}>
                    ${p.stock <= 0 ? 'Out of Stock' : 'Add to Cart 🛒'}
                </button>
            </div>
        `;
        list.appendChild(card);
    });
}

// =============================================================================
// 7 & 8. SHOPPING CART & STOCK VALIDATION
// =============================================================================

function addToCart(productId, quantity = 1) {
    const product = state.products.find(p => p.id === productId);
    if (!product) {
        showToast('Product not found.', 'error');
        return;
    }

    if (product.stock <= 0) {
        showToast(`Sorry, ${product.name} is Out of Stock!`, 'error');
        return;
    }

    const existing = state.cart.find(it => it.product.id === productId);
    if (existing) {
        const newQty = existing.quantity + quantity;
        if (newQty > product.stock) {
            showToast(`Cannot add more. You have ${existing.quantity} in cart, only ${product.stock} in stock.`, 'error');
            return;
        }
        existing.quantity = newQty;
        showToast(`Updated ${product.name} quantity to ${newQty} in cart.`, 'success');
    } else {
        if (quantity > product.stock) {
            showToast(`Only ${product.stock} units available in stock.`, 'error');
            return;
        }
        state.cart.push({ product, quantity });
        showToast(`Added ${quantity} x ${product.name} to cart.`, 'success');
    }

    updateCartUI();
}

function updateCartQuantity(productId, delta) {
    const item = state.cart.find(it => it.product.id === productId);
    if (!item) return;

    const newQty = item.quantity + delta;
    if (newQty <= 0) {
        removeFromCart(productId);
        return;
    }

    if (newQty > item.product.stock) {
        showToast(`Maximum available stock is ${item.product.stock}.`, 'error');
        return;
    }

    item.quantity = newQty;
    updateCartUI();
}

function removeFromCart(productId) {
    const idx = state.cart.findIndex(it => it.product.id === productId);
    if (idx !== -1) {
        const removed = state.cart[idx];
        state.cart.splice(idx, 1);
        updateCartUI();
        showToast(`Removed ${removed.product.name} from cart.`, 'info');
    }
}

function updateCartUI() {
    const countEl = document.getElementById('cart-counter');
    const drawerCountEl = document.getElementById('drawer-cart-count');
    const container = document.getElementById('cart-items-container');
    const subtotalEl = document.getElementById('cart-subtotal');
    const deliveryEl = document.getElementById('cart-delivery');
    const totalEl = document.getElementById('cart-total');

    let totalItems = 0;
    let subtotal = 0;

    state.cart.forEach(it => {
        totalItems += it.quantity;
        subtotal += it.product.price * it.quantity;
    });

    countEl.textContent = totalItems;
    drawerCountEl.textContent = `${totalItems} item${totalItems === 1 ? '' : 's'}`;

    if (state.cart.length === 0) {
        container.innerHTML = `
            <div class="empty-state-card">
                <div class="empty-icon">🛒</div>
                <h4>Your cart is empty</h4>
                <p>Browse products or ask our AI assistant to find great deals!</p>
            </div>
        `;
        subtotalEl.textContent = '₹0.00';
        deliveryEl.textContent = '₹0.00';
        totalEl.textContent = '₹0.00';
        return;
    }

    container.innerHTML = '';
    state.cart.forEach(it => {
        const p = it.product;
        const lineTotal = p.price * it.quantity;
        const isExceeding = it.quantity > p.stock;

        const row = document.createElement('div');
        row.className = 'cart-item-row';
        row.innerHTML = `
            <img src="${p.imageUrl}" alt="${p.name}" class="cart-thumb"
                 onerror="this.src='https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=500&auto=format&fit=crop&q=80';">
            <div class="cart-item-info">
                <div class="cart-item-title">${p.name}</div>
                <div class="cart-item-price">₹${p.price.toLocaleString('en-IN')} each (Stock: ${p.stock})</div>
                <div class="cart-item-subtotal">₹${lineTotal.toLocaleString('en-IN')}</div>
                ${isExceeding ? `<span style="color:var(--accent-rose); font-size:0.75rem; font-weight:700;">⚠️ Exceeds available stock (${p.stock})</span>` : ''}
            </div>
            <div class="qty-controls">
                <button class="qty-btn" onclick="updateCartQuantity(${p.id}, -1)">-</button>
                <span class="qty-val">${it.quantity}</span>
                <button class="qty-btn" onclick="updateCartQuantity(${p.id}, 1)" ${it.quantity >= p.stock ? 'disabled' : ''}>+</button>
            </div>
            <button class="item-delete-btn" onclick="removeFromCart(${p.id})" title="Remove item">✕</button>
        `;
        container.appendChild(row);
    });

    const deliveryFee = (subtotal === 0 || subtotal >= 1000) ? 0 : 50;
    const grandTotal = subtotal + deliveryFee;

    subtotalEl.textContent = `₹${subtotal.toLocaleString('en-IN', { minimumFractionDigits: 2 })}`;
    deliveryEl.textContent = deliveryFee === 0 ? 'FREE' : `₹${deliveryFee.toFixed(2)}`;
    totalEl.textContent = `₹${grandTotal.toLocaleString('en-IN', { minimumFractionDigits: 2 })}`;

    const deliveryPerk = document.getElementById('delivery-perk');
    if (subtotal >= 1000) {
        deliveryPerk.textContent = '🎉 You qualified for FREE Delivery!';
        deliveryPerk.style.color = 'var(--accent-emerald)';
    } else {
        const remaining = 1000 - subtotal;
        deliveryPerk.textContent = `🚚 Add ₹${remaining.toFixed(0)} more for FREE Delivery!`;
        deliveryPerk.style.color = 'var(--neutral-500)';
    }
}

// 8. Cart Validation Before Proceeding to Checkout
function handleProceedToCheckout() {
    const banner = document.getElementById('cart-validation-banner');
    banner.style.display = 'none';

    if (state.cart.length === 0) {
        showToast('Your shopping cart is empty!', 'error');
        return;
    }

    // Check stock for all items
    const errors = [];
    state.cart.forEach(it => {
        const p = it.product;
        if (p.stock <= 0) {
            errors.push(`'${p.name}' is out of stock. Please remove it from your cart.`);
        } else if (it.quantity > p.stock) {
            errors.push(`Requested quantity (${it.quantity}) for '${p.name}' exceeds available stock (${p.stock}).`);
        }
    });

    if (errors.length > 0) {
        banner.innerHTML = `<strong>⚠️ Stock Validation Error:</strong><br>${errors.join('<br>')}`;
        banner.style.display = 'block';
        showToast('Cannot proceed: please resolve stock issues in your cart.', 'error');
        return;
    }

    // Close drawer & open checkout modal
    document.getElementById('cart-drawer').classList.remove('active');
    document.getElementById('cart-overlay').classList.remove('active');

    // Calculate total
    let subtotal = 0;
    state.cart.forEach(it => subtotal += it.product.price * it.quantity);
    const deliveryFee = (subtotal === 0 || subtotal >= 1000) ? 0 : 50;
    const total = subtotal + deliveryFee;

    document.getElementById('checkout-total-price').textContent = `₹${total.toLocaleString('en-IN', { minimumFractionDigits: 2 })}`;
    document.getElementById('checkout-modal').classList.add('active');
}

// =============================================================================
// 9, 10, 11. CHECKOUT, ADDRESS, PAYMENT & ORDER CONFIRMATION
// =============================================================================

async function handleCheckoutSubmit(e) {
    e.preventDefault();

    // 9. Delivery Address Fields
    const fullName = document.getElementById('addr-fullname').value.trim();
    const door = document.getElementById('addr-door').value.trim();
    const street = document.getElementById('addr-street').value.trim();
    const city = document.getElementById('addr-city').value.trim();
    const stateVal = document.getElementById('addr-state').value.trim();
    const pincode = document.getElementById('addr-pincode').value.trim();

    if (!fullName || !door || !street || !city || !stateVal || !pincode) {
        showToast('Please fill in all address fields.', 'error');
        return;
    }

    // 10. Payment Method & Validation
    const selectedMethod = document.querySelector('input[name="payment-method"]:checked').value;
    let paymentDetails = '';
    let txnId = '';

    if (selectedMethod === 'UPI') {
        const upiId = document.getElementById('upi-id-input').value.trim();
        if (!upiId || !upiId.includes('@') || upiId.length < 4) {
            showToast('Please enter a valid UPI ID containing "@" (e.g. user@okhdfcbank)', 'error');
            return;
        }
        txnId = `UPI-${Date.now().toString().slice(-6)}-${Math.floor(1000 + Math.random() * 9000)}`;
        paymentDetails = `UPI (ID: ${upiId}) | Txn ID: ${txnId}`;
    } else if (selectedMethod === 'CARD') {
        const cardNum = document.getElementById('card-number-input').value.replace(/\s+/g, '');
        const cardHolder = document.getElementById('card-holder-input').value.trim();
        const exp = document.getElementById('card-exp-input').value.trim();
        const cvv = document.getElementById('card-cvv-input').value.trim();

        if (cardNum.length < 12 || !cardHolder || !exp || !cvv) {
            showToast('Please provide valid card details (16-digit card, holder name, MM/YY, CVV).', 'error');
            return;
        }
        const masked = '**** **** **** ' + cardNum.slice(-4);
        txnId = `CARD-${Date.now().toString().slice(-6)}-${Math.floor(1000 + Math.random() * 9000)}`;
        paymentDetails = `Card (${masked}) | Holder: ${cardHolder} | Txn ID: ${txnId}`;
    } else if (selectedMethod === 'COD') {
        const codPin = Math.floor(1000 + Math.random() * 9000);
        txnId = `COD-${Date.now().toString().slice(-6)}-${codPin}`;
        paymentDetails = `Cash on Delivery | Pay at Doorstep | Verification PIN: ${codPin}`;
    }

    // Compute totals
    let subtotal = 0;
    state.cart.forEach(it => subtotal += it.product.price * it.quantity);
    const deliveryFee = (subtotal === 0 || subtotal >= 1000) ? 0 : 50;
    const totalAmount = subtotal + deliveryFee;

    // Call Java backend checkout if online
    if (state.isBackendOnline) {
        try {
            await fetch('/api/checkout', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    fullName, doorNumber: door, street, city, state: stateVal, pincode,
                    paymentType: selectedMethod,
                    upiId: document.getElementById('upi-id-input').value.trim(),
                    cardNumber: document.getElementById('card-number-input').value.trim(),
                    cardHolder: document.getElementById('card-holder-input').value.trim()
                })
            });
        } catch (e) {
            console.warn('Backend checkout call failed, proceeding with local confirmation:', e);
        }
    }

    // Reduce stock in local state
    state.cart.forEach(it => {
        const catalogItem = state.products.find(p => p.id === it.product.id);
        if (catalogItem) {
            catalogItem.stock -= it.quantity;
        }
    });

    // 11. Order Confirmation Generation
    const orderId = `SW-${new Date().toISOString().slice(0, 10).replace(/-/g, '')}-${Math.floor(1000 + Math.random() * 9000)}`;
    displayOrderConfirmation({
        orderId,
        items: [...state.cart],
        address: `${fullName}<br>${door}, ${street}<br>${city}, ${stateVal} - ${pincode}`,
        paymentMethod: selectedMethod,
        paymentDetails,
        totalAmount
    });

    // Clear cart
    state.cart = [];
    updateCartUI();
    renderProducts();

    // Close checkout modal
    document.getElementById('checkout-modal').classList.remove('active');
    showToast('🎉 Order placed successfully!', 'success');
}

function displayOrderConfirmation(order) {
    document.getElementById('conf-order-id').textContent = `Order ID: ${order.orderId}`;

    const tbody = document.getElementById('conf-items-tbody');
    tbody.innerHTML = '';
    order.items.forEach(it => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${it.product.name}</td>
            <td>${it.quantity}</td>
            <td>₹${it.product.price.toLocaleString('en-IN')}</td>
            <td><strong>₹${(it.product.price * it.quantity).toLocaleString('en-IN')}</strong></td>
        `;
        tbody.appendChild(tr);
    });

    document.getElementById('conf-address-text').innerHTML = order.address;
    document.getElementById('conf-payment-text').innerHTML = `
        <strong>Payment Method:</strong> ${order.paymentMethod}<br>
        <strong>Details:</strong> ${order.paymentDetails}<br>
        <strong>Status:</strong> <span style="color:var(--accent-emerald); font-weight:700;">Order Confirmed Successfully</span>
    `;
    document.getElementById('conf-total-text').textContent = `₹${order.totalAmount.toLocaleString('en-IN', { minimumFractionDigits: 2 })}`;

    document.getElementById('order-success-modal').classList.add('active');
}

// =============================================================================
// TOAST UTILITY
// =============================================================================

function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    let icon = 'ℹ️';
    if (type === 'success') icon = '✅';
    if (type === 'error') icon = '⚠️';

    toast.innerHTML = `<span>${icon}</span> <span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%)';
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}
