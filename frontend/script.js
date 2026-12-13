
const API_URL = "http://localhost:8080/api";

let CUSTOMER_ID = 1;
let VENDOR_ID = 1;
let CURRENT_ROLE = null;
let CURRENT_USER = null;
let allProducts = [];

// ======================================
// COMMON API FUNCTIONS
// ======================================

async function apiRequest(url, options = {}) {
    const response = await fetch(url, options);
    const text = await response.text();

    let result = text;

    try {
        result = text ? JSON.parse(text) : null;
    } catch (error) {
        // Response is plain text
    }

    if (!response.ok) {
        throw new Error(
            typeof result === "string"
                ? result
                : JSON.stringify(result)
        );
    }

    return result;
}

function createElement(tag, value, className) {
    const element = document.createElement(tag);
    element.textContent = value ?? "";

    if (className) {
        element.className = className;
    }

    return element;
}

function createButton(label, action) {
    const button = document.createElement("button");
    button.textContent = label;
    button.type = "button";
    button.onclick = action;
    return button;
}

function showMessage(container, message) {
    if (container) {
        container.textContent = message;
    }
}

function addText(parent, label, value) {
    const p = document.createElement("p");
    p.textContent = `${label}: ${value ?? "N/A"}`;
    parent.appendChild(p);
}

// ======================================
// ROLE ACCESS AND NAVIGATION
// ======================================

function applyRoleAccess() {
    const role = CURRENT_ROLE || "GUEST";

    document.querySelectorAll("[data-roles]").forEach(element => {
        const allowedRoles = element.dataset.roles.split(",");

        element.hidden = !(
            allowedRoles.includes("ALL") ||
            allowedRoles.includes(role)
        );
    });
}

function showPage(pageId) {
    const pagePermissions = {
        home: ["GUEST", "CUSTOMER", "VENDOR", "ADMIN"],
        products: ["GUEST", "CUSTOMER", "VENDOR", "ADMIN"],
        details: ["GUEST", "CUSTOMER", "VENDOR", "ADMIN"],
        login: ["GUEST"],
        register: ["GUEST"],
        cart: ["CUSTOMER"],
        checkout: ["CUSTOMER"],
        orders: ["CUSTOMER"],
        reviews: ["CUSTOMER"],
        refunds: ["CUSTOMER"],
        vendor: ["VENDOR"],
        admin: ["ADMIN"]
    };

    const role = CURRENT_ROLE || "GUEST";

    if (
        !pagePermissions[pageId] ||
        !pagePermissions[pageId].includes(role)
    ) {
        alert("You are not authorized to access this page.");
        return;
    }

    document.querySelectorAll(".page").forEach(page => {
        page.hidden = true;
    });

    const selectedPage = document.getElementById(pageId);

    if (selectedPage) {
        selectedPage.hidden = false;
    }

    if (pageId === "products") loadProducts();
    if (pageId === "cart") loadCart();
    if (pageId === "orders") loadOrders();

    if (pageId === "vendor") {
        showVendorSection("vendorProducts");
    }

    if (pageId === "admin") {
        showAdminSection("adminProducts");
    }
}

function logout() {
    CURRENT_ROLE = null;
    CURRENT_USER = null;

    CUSTOMER_ID = 1;
    VENDOR_ID = 1;

    applyRoleAccess();

    alert("You have successfully logged out.");

    showPage("home");
}

// ======================================
// LOGIN
// ======================================

async function loginCustomer(event) {
    event.preventDefault();

    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value;
    const role = document.getElementById("loginRole").value;

    if (!email || !password) {
        alert("Please enter email and password.");
        return;
    }

    try {
        // ADMIN LOGIN
        if (role === "ADMIN") {
            if (
                email.toLowerCase() === "admin@markethub.com" &&
                password === "admin123"
            ) {
                CURRENT_ROLE = "ADMIN";
                CURRENT_USER = { name: "Administrator", email };

                applyRoleAccess();
                document.getElementById("loginForm").reset();

                alert("Welcome Admin!");
                showPage("admin");
                return;
            }

            alert("Invalid admin credentials.");
            return;
        }

        // CUSTOMER LOGIN
        if (role === "CUSTOMER") {
            const customers = await apiRequest(
                `${API_URL}/customers`
            );

            const customer = customers.find(c =>
                c.email &&
                c.email.toLowerCase() === email.toLowerCase()
            );

            if (!customer) {
                alert("Customer not found. Please register first.");
                return;
            }

            CUSTOMER_ID = customer.id;
            CURRENT_ROLE = "CUSTOMER";
            CURRENT_USER = customer;

            applyRoleAccess();
            document.getElementById("loginForm").reset();

            alert(`Welcome ${customer.name}!`);
            showPage("home");
            return;
        }

        // VENDOR LOGIN
        if (role === "VENDOR") {
            const vendors = await apiRequest(
                `${API_URL}/vendors`
            );

            const vendor = vendors.find(v =>
                v.email &&
                v.email.toLowerCase() === email.toLowerCase()
            );

            if (!vendor) {
                alert("Vendor account not found.");
                return;
            }

            if (vendor.status !== "APPROVED") {
                alert("Your vendor account is not approved.");
                return;
            }

            VENDOR_ID = vendor.id;
            CURRENT_ROLE = "VENDOR";
            CURRENT_USER = vendor;

            applyRoleAccess();
            document.getElementById("loginForm").reset();

            alert(`Welcome ${vendor.name}!`);
            showPage("vendor");
        }

    } catch (error) {
        alert("Login failed: " + error.message);
    }
}

// ======================================
// CUSTOMER REGISTRATION
// ======================================

async function registerCustomer(event) {
    event.preventDefault();

    const customer = {
        name: document.getElementById("customerName").value.trim(),
        email: document.getElementById("customerEmail").value.trim(),
        password: document.getElementById("customerPassword").value,
        phone: document.getElementById("customerPhone").value.trim()
    };

    if (
        !customer.name ||
        !customer.email ||
        !customer.password ||
        !customer.phone
    ) {
        alert("Please fill all registration fields.");
        return;
    }

    try {
        await apiRequest(`${API_URL}/customers`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customer)
        });

        alert("Registration successful! Please login.");

        document.getElementById("registerForm").reset();
        showPage("login");

    } catch (error) {
        alert("Registration failed: " + error.message);
    }
}

// ======================================
// PRODUCTS
// ======================================

async function loadProducts() {
    const list = document.getElementById("productList");
    if (!list) return;

    list.textContent = "Loading products...";

    try {
        allProducts = await apiRequest(`${API_URL}/products`);
        displayProducts(allProducts);
    } catch (error) {
        showMessage(list, "Unable to load products: " + error.message);
    }
}

function displayProducts(products) {
    const list = document.getElementById("productList");
    if (!list) return;

    list.innerHTML = "";

    if (!products || products.length === 0) {
        list.textContent = "No products found.";
        return;
    }

    products.forEach(product => {
        const card = createElement("div", "", "product-card");

        card.appendChild(createElement("h3", product.productName));
        card.appendChild(createElement("p", product.description));

        addText(card, "Price", `₹${product.price}`);
        addText(card, "Stock", product.stockQuantity);

        card.appendChild(
            createButton("View Details", () => viewProduct(product.id))
        );

        const cartButton = createButton(
            "Add to Cart",
            () => addToCart(product.id)
        );

        cartButton.disabled = product.stockQuantity <= 0;

        card.appendChild(cartButton);
        list.appendChild(card);
    });
}

// ======================================
// SEARCH PRODUCTS
// ======================================

function searchProducts() {
    const search = document.getElementById("searchInput");
    if (!search) return;

    const keyword = search.value.toLowerCase().trim();

    const filtered = allProducts.filter(product =>
        (product.productName || "").toLowerCase().includes(keyword) ||
        (product.description || "").toLowerCase().includes(keyword)
    );

    document.querySelectorAll(".page").forEach(page => {
        page.hidden = true;
    });

    document.getElementById("products").hidden = false;

    displayProducts(filtered);
}

// ======================================
// PRODUCT DETAILS
// ======================================

async function viewProduct(id) {
    try {
        const product = await apiRequest(`${API_URL}/products/${id}`);

        const container = document.getElementById("productDetails");
        container.innerHTML = "";

        container.appendChild(createElement("h3", product.productName));
        container.appendChild(createElement("p", product.description));

        addText(container, "Price", `₹${product.price}`);
        addText(container, "Stock", product.stockQuantity);

        addText(
            container,
            "Seller",
            product.vendor?.businessName || "Marketplace seller"
        );

        const button = createButton(
            "Add to Cart",
            () => addToCart(product.id)
        );

        button.disabled = product.stockQuantity <= 0;

        container.appendChild(button);

        container.appendChild(
            createButton("Back to Products", () => showPage("products"))
        );

        showPage("details");

    } catch (error) {
        alert("Unable to load product: " + error.message);
    }
}

// ======================================
// CUSTOMER CART
// ======================================

async function addToCart(productId) {
    if (CURRENT_ROLE !== "CUSTOMER") {
        alert("Please login as a customer to add products to your cart.");
        showPage("login");
        return;
    }

    try {
        await apiRequest(
            `${API_URL}/cart/add?customerId=${CUSTOMER_ID}&productId=${productId}&quantity=1`,
            { method: "POST" }
        );

        alert("Product added to cart successfully!");

    } catch (error) {
        alert("Unable to add product: " + error.message);
    }
}

async function loadCart() {
    const container = document.getElementById("cartItems");
    const totalElement = document.getElementById("cartTotal");

    if (!container || !totalElement) return;

    container.textContent = "Loading cart...";
    totalElement.textContent = "";

    try {
        const items = await apiRequest(`${API_URL}/cart/${CUSTOMER_ID}`);

        container.innerHTML = "";

        if (!items || items.length === 0) {
            container.textContent = "Your cart is empty.";
            return;
        }

        let total = 0;

        items.forEach(item => {
            const price = Number(item.product.price);
            const subtotal = price * item.quantity;

            total += subtotal;

            const row = createElement("div", "", "product-card");

            row.appendChild(
                createElement("h3", item.product.productName)
            );

            addText(row, "Price", `₹${price}`);
            addText(row, "Quantity", item.quantity);
            addText(row, "Subtotal", `₹${subtotal}`);

            const decrease = createButton(
                "-",
                () => updateCartQuantity(item.id, item.quantity - 1)
            );

            decrease.disabled = item.quantity <= 1;
            row.appendChild(decrease);

            row.appendChild(
                createButton(
                    "+",
                    () => updateCartQuantity(item.id, item.quantity + 1)
                )
            );

            row.appendChild(
                createButton("Remove", () => removeCartItem(item.id))
            );

            container.appendChild(row);
        });

        totalElement.textContent = `Total: ₹${total}`;

    } catch (error) {
        showMessage(container, "Unable to load cart: " + error.message);
    }
}

async function updateCartQuantity(itemId, quantity) {
    if (quantity < 1) return;

    try {
        await apiRequest(
            `${API_URL}/cart/update?customerId=${CUSTOMER_ID}&itemId=${itemId}&quantity=${quantity}`,
            { method: "PUT" }
        );

        loadCart();

    } catch (error) {
        alert("Unable to update quantity: " + error.message);
    }
}

async function removeCartItem(itemId) {
    if (!confirm("Remove this product from your cart?")) return;

    try {
        await apiRequest(
            `${API_URL}/cart/remove?customerId=${CUSTOMER_ID}&itemId=${itemId}`,
            { method: "DELETE" }
        );

        alert("Product removed from cart.");
        loadCart();

    } catch (error) {
        alert("Unable to remove product: " + error.message);
    }
}

// ======================================
// CHECKOUT AND PAYMENT
// ======================================

async function placeOrder() {
    if (CURRENT_ROLE !== "CUSTOMER") {
        alert("Only customers can place orders.");
        return;
    }

    const address = document.getElementById("shippingAddress").value.trim();

    if (!address) {
        alert("Please enter your shipping address.");
        return;
    }

    try {
        const result = await apiRequest(
            `${API_URL}/orders/place?customerId=${CUSTOMER_ID}&shippingAddress=${encodeURIComponent(address)}`,
            { method: "POST" }
        );

        alert(`Order placed successfully! Order ID: ${result.id}`);

        document.getElementById("shippingAddress").value = "";

        showPage("orders");

    } catch (error) {
        alert("Order failed: " + error.message);
    }
}

// ======================================
// CUSTOMER ORDERS
// ======================================


async function loadOrders() {
    const container = document.getElementById("orderList");
    if (!container) return;

    container.textContent = "Loading orders...";

    try {
        const orders = await apiRequest(
            `${API_URL}/orders/customer/${CUSTOMER_ID}`
        );

        container.innerHTML = "";

        if (!orders || orders.length === 0) {
            container.textContent = "No orders found.";
            return;
        }

        orders.forEach(order => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", `Order #${order.id}`)
            );

            addText(card, "Amount", `₹${order.totalAmount}`);
            addText(card, "Order Status", order.orderStatus);
            addText(card, "Payment", order.paymentStatus);
            addText(card, "Address", order.shippingAddress);

            if (order.paymentStatus === "PENDING") {
                card.appendChild(
                    createButton("Pay Now", () => payForOrder(order.id))
                );
            } else {
                card.appendChild(
                    createElement("p", "Payment completed.")
                );
            }

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load orders: " + error.message);
    }
}


async function payForOrder(orderId) {
    if (CURRENT_ROLE !== "CUSTOMER") {
        alert("Please login as a customer.");
        return;
    }

    if (!confirm(`Proceed with demo UPI payment for Order #${orderId}?`)) {
        return;
    }

    const transactionId = "DEMO-" + Date.now();

    try {
        const payment = await apiRequest(
            `${API_URL}/payments/make?orderId=${orderId}&paymentMethod=UPI&transactionId=${transactionId}`,
            { method: "POST" }
        );

        alert(
            `Payment recorded successfully!\nOrder ID: ${orderId}\nTransaction ID: ${transactionId}`
        );

        loadOrders();

    } catch (error) {
        alert("Payment failed: " + error.message);
    }
}

// ======================================
// CUSTOMER REFUNDS
// ======================================

async function requestRefund() {
    const orderId = document.getElementById("refundOrderId").value.trim();
    const reason = document.getElementById("refundReason").value.trim();

    if (!orderId || !reason) {
        alert("Please enter Order ID and refund reason.");
        return;
    }

    try {
        await apiRequest(
            `${API_URL}/refunds/request?customerId=${CUSTOMER_ID}&orderId=${encodeURIComponent(orderId)}&reason=${encodeURIComponent(reason)}`,
            { method: "POST" }
        );

        alert("Refund request submitted successfully!");

        document.getElementById("refundOrderId").value = "";
        document.getElementById("refundReason").value = "";

    } catch (error) {
        alert("Unable to request refund: " + error.message);
    }
}

// ======================================
// VENDOR DASHBOARD
// ======================================

function showVendorSection(sectionId) {
    if (CURRENT_ROLE !== "VENDOR") {
        alert("Only vendors can access this section.");
        return;
    }

    document.querySelectorAll(".vendor-section").forEach(section => {
        section.hidden = true;
    });

    const selected = document.getElementById(sectionId);

    if (selected) selected.hidden = false;

    if (sectionId === "vendorProducts") loadVendorProducts();
    if (sectionId === "vendorOrders") loadVendorOrders();
}



async function loadVendorProducts() {
    const container = document.getElementById("vendorProductList");

    if (!container) {
        console.error("vendorProductList element not found in HTML");
        return;
    }

    container.textContent = "Loading your products...";

    try {
        console.log("Current Vendor ID:", VENDOR_ID);

        const products = await apiRequest(
            `${API_URL}/products/vendor/${VENDOR_ID}`
        );

        console.log("Vendor Products:", products);

        container.innerHTML = "";

        if (!Array.isArray(products) || products.length === 0) {
            container.textContent = "No products found for this vendor.";
            return;
        }

        products.forEach(product => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", product.productName)
            );

            addText(card, "Description", product.description);
            addText(card, "Price", `₹${product.price}`);
            addText(card, "Stock", product.stockQuantity);

            card.appendChild(
                createButton("Edit", () => editVendorProduct(product))
            );

            card.appendChild(
                createButton("Delete", () => deleteVendorProduct(product.id))
            );

            container.appendChild(card);
        });

    } catch (error) {
        console.error("Vendor product error:", error);

        container.textContent =
            "Unable to load products: " + error.message;
    }
}


async function addVendorProduct(event) {
    event.preventDefault();

    if (CURRENT_ROLE !== "VENDOR") {
        alert("Only vendors can add products.");
        return;
    }

    const productName =
        document.getElementById("vendorProductName").value.trim();

    const description =
        document.getElementById("vendorProductDescription").value.trim();

    const price =
        Number(document.getElementById("vendorProductPrice").value);

    const stockQuantity =
        Number(document.getElementById("vendorProductStock").value);

    const categoryId =
        Number(document.getElementById("vendorCategoryId").value);

    if (
        !productName ||
        !description ||
        price <= 0 ||
        stockQuantity < 0 ||
        categoryId <= 0
    ) {
        alert("Please enter valid product details.");
        return;
    }

    const product = {
        productName,
        description,
        price,
        stockQuantity,
        status: "ACTIVE",
        category: { id: categoryId }
    };

    try {
        await apiRequest(
            `${API_URL}/products/vendor/${VENDOR_ID}`,
            {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(product)
            }
        );

        alert("Product added successfully!");

        document.getElementById("addProductForm").reset();
        showVendorSection("vendorProducts");

    } catch (error) {
        alert("Unable to add product: " + error.message);
    }
}

async function editVendorProduct(product) {
    const productName = prompt("Enter new product name:", product.productName);
    if (productName === null) return;

    const price = prompt("Enter new price:", product.price);
    if (price === null) return;

    const stock = prompt("Enter new stock quantity:", product.stockQuantity);
    if (stock === null) return;

    const description = prompt(
        "Enter new description:",
        product.description || ""
    );

    if (description === null) return;

    if (
        !productName.trim() ||
        Number(price) <= 0 ||
        Number(stock) < 0
    ) {
        alert("Please enter valid product details.");
        return;
    }

    const updatedProduct = {
        productName: productName.trim(),
        description: description.trim(),
        price: Number(price),
        stockQuantity: Number(stock),
        status: product.status,
        category: product.category
    };

    try {
        await apiRequest(
            `${API_URL}/products/vendor/${VENDOR_ID}/${product.id}`,
            {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(updatedProduct)
            }
        );

        alert("Product updated successfully!");
        loadVendorProducts();

    } catch (error) {
        alert("Unable to update product: " + error.message);
    }
}

async function deleteVendorProduct(productId) {
    if (CURRENT_ROLE !== "VENDOR") {
        alert("Only vendors can delete products.");
        return;
    }

    if (!confirm("Are you sure you want to delete this product?")) return;

    try {
        await apiRequest(
            `${API_URL}/products/vendor/${VENDOR_ID}/${productId}`,
            { method: "DELETE" }
        );

        alert("Product deleted successfully!");
        loadVendorProducts();

    } catch (error) {
        alert("Unable to delete product: " + error.message);
    }
}

async function loadVendorOrders() {
    const container = document.getElementById("vendorOrderList");
    if (!container) return;

    container.textContent =
        "Vendor-specific order listing is not yet available in the backend.";
}

// ======================================
// ADMIN DASHBOARD
// ======================================

function showAdminSection(sectionId) {
    if (CURRENT_ROLE !== "ADMIN") {
        alert("Only administrators can access this section.");
        return;
    }

    document.querySelectorAll(".admin-section").forEach(section => {
        section.hidden = true;
    });

    const selected = document.getElementById(sectionId);

    if (selected) selected.hidden = false;

    if (sectionId === "adminProducts") loadAdminProducts();
    if (sectionId === "adminVendors") loadAdminVendors();
    if (sectionId === "adminCustomers") loadAdminCustomers();
    if (sectionId === "adminOrders") loadAdminOrders();
    if (sectionId === "adminPayments") loadAdminPayments();
    if (sectionId === "adminRefunds") loadAdminRefunds();
}

// ======================================
// ADMIN - PRODUCTS
// ======================================

async function loadAdminProducts() {
    const container = document.getElementById("adminProductList");
    if (!container) return;

    container.textContent = "Loading all products...";

    try {
        const products = await apiRequest(`${API_URL}/products`);

        container.innerHTML = "";

        if (!products || products.length === 0) {
            container.textContent = "No products available.";
            return;
        }

        products.forEach(product => {
            const card = createElement("div", "", "product-card");

            card.appendChild(createElement("h3", product.productName));

            addText(card, "Price", `₹${product.price}`);
            addText(card, "Stock", product.stockQuantity);
            addText(
                card,
                "Vendor",
                product.vendor?.businessName || "Unknown"
            );
            addText(card, "Status", product.status);

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load products: " + error.message);
    }
}

// ======================================
// ADMIN - VENDORS
// ======================================

async function loadAdminVendors() {
    const container = document.getElementById("adminVendorList");
    if (!container) return;

    container.textContent = "Loading vendors...";

    try {
        const vendors = await apiRequest(`${API_URL}/vendors`);

        container.innerHTML = "";

        if (!vendors || vendors.length === 0) {
            container.textContent = "No vendors registered.";
            return;
        }

        vendors.forEach(vendor => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", vendor.businessName || vendor.name)
            );

            addText(card, "Owner", vendor.name);
            addText(card, "Email", vendor.email);
            addText(card, "Phone", vendor.phone);
            addText(card, "Status", vendor.status);

            if (vendor.status !== "APPROVED") {
                card.appendChild(
                    createButton(
                        "Approve",
                        () => updateVendorStatus(vendor.id, "approve")
                    )
                );
            }

            if (vendor.status !== "REJECTED") {
                card.appendChild(
                    createButton(
                        "Reject",
                        () => updateVendorStatus(vendor.id, "reject")
                    )
                );
            }

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load vendors: " + error.message);
    }
}

async function updateVendorStatus(vendorId, action) {
    if (CURRENT_ROLE !== "ADMIN") {
        alert("Only administrators can manage vendors.");
        return;
    }

    if (!confirm(`Are you sure you want to ${action} this vendor?`)) return;

    try {
        await apiRequest(
            `${API_URL}/vendors/${vendorId}/${action}`,
            { method: "PUT" }
        );

        alert(`Vendor ${action}d successfully!`);
        loadAdminVendors();

    } catch (error) {
        alert("Unable to update vendor: " + error.message);
    }
}

// ======================================
// ADMIN - CUSTOMERS
// ======================================

async function loadAdminCustomers() {
    const container = document.getElementById("adminCustomerList");
    if (!container) return;

    container.textContent = "Loading customers...";

    try {
        const customers = await apiRequest(`${API_URL}/customers`);

        container.innerHTML = "";

        if (!customers || customers.length === 0) {
            container.textContent = "No customers registered.";
            return;
        }

        customers.forEach(customer => {
            const card = createElement("div", "", "product-card");

            card.appendChild(createElement("h3", customer.name));
            addText(card, "Email", customer.email);
            addText(card, "Phone", customer.phone);

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load customers: " + error.message);
    }
}

// ======================================
// ADMIN - ORDERS
// ======================================

async function loadAdminOrders() {
    const container = document.getElementById("adminOrderList");
    if (!container) return;

    container.textContent = "Loading orders...";

    try {
        const orders = await apiRequest(`${API_URL}/orders`);

        container.innerHTML = "";

        if (!orders || orders.length === 0) {
            container.textContent = "No orders found.";
            return;
        }

        orders.forEach(order => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", `Order #${order.id}`)
            );

            addText(card, "Customer", order.customer?.name);
            addText(card, "Email", order.customer?.email);
            addText(card, "Amount", `₹${order.totalAmount}`);
            addText(card, "Payment", order.paymentStatus);
            addText(card, "Order Status", order.orderStatus);
            addText(card, "Address", order.shippingAddress);

            addText(
                card,
                "Date",
                order.orderDate
                    ? new Date(order.orderDate).toLocaleString()
                    : "N/A"
            );

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load orders: " + error.message);
    }
}

// ======================================
// ADMIN - PAYMENTS
// ======================================

async function loadAdminPayments() {
    const container = document.getElementById("adminPaymentList");
    if (!container) return;

    container.textContent = "Loading payments...";

    try {
        const payments = await apiRequest(`${API_URL}/payments`);

        container.innerHTML = "";

        if (!payments || payments.length === 0) {
            container.textContent = "No payments found.";
            return;
        }

        payments.forEach(payment => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", `Payment #${payment.id}`)
            );

            addText(
                card,
                "Order ID",
                payment.order?.id ?? payment.orderId
            );

            addText(card, "Amount", `₹${payment.amount ?? "N/A"}`);

            addText(card, "Payment Method", payment.paymentMethod);
            addText(card, "Transaction ID", payment.transactionId);

            addText(
                card,
                "Status",
                payment.paymentStatus ?? payment.status
            );

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load payments: " + error.message);
    }
}

// ======================================
// ADMIN - REFUNDS
// ======================================

async function loadAdminRefunds() {
    const container = document.getElementById("adminRefundList");
    if (!container) return;

    container.textContent = "Loading refunds...";

    try {
        const refunds = await apiRequest(`${API_URL}/refunds`);

        container.innerHTML = "";

        if (!Array.isArray(refunds) || refunds.length === 0) {
            container.textContent = "No refund requests found.";
            return;
        }

        refunds.forEach(refund => {
            const card = createElement("div", "", "product-card");

            card.appendChild(
                createElement("h3", `Refund #${refund.id}`)
            );

            addText(card, "Customer", refund.customer?.name);
            addText(
                card,
                "Order ID",
                refund.order?.id ?? refund.orderId
            );
            addText(card, "Reason", refund.reason);
            addText(card, "Status", refund.status ?? "Pending");

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(container, "Unable to load refunds: " + error.message);
        console.error("Refund loading error:", error);
    }
}

// ======================================
// PAGE INITIALIZATION
// ======================================

document.addEventListener("DOMContentLoaded", () => {
    applyRoleAccess();
    showPage("home");

    const searchInput = document.getElementById("searchInput");

    if (searchInput) {
        searchInput.addEventListener("input", searchProducts);
    }

    const addProductForm = document.getElementById("addProductForm");

    if (addProductForm) {
        addProductForm.addEventListener("submit", addVendorProduct);
    }

    const loginForm = document.getElementById("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", loginCustomer);
    }

    const registerForm = document.getElementById("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", registerCustomer);
    }
});
