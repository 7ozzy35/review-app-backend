const API_BASE = "/api/v1"; // Backend kök path'i ile aynı

let accessToken = null;

export function setToken(token) {
  accessToken = token;
  localStorage.setItem("accessToken", token);
}

export function loadTokenFromStorage() {
  const token = localStorage.getItem("accessToken");
  accessToken = token;
  return token;
}

function authHeaders() {
  const headers = { "Content-Type": "application/json" };
  if (accessToken) {
    headers["Authorization"] = `Bearer ${accessToken}`;
  }
  return headers;
}

// AUTH
export async function login(username, password) {
  const res = await fetch(`${API_BASE}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });
  if (!res.ok) throw new Error("Giriş başarısız");
  return res.json(); // AuthResponseDto
}

// PRODUCTS
export async function getProducts() {
  const res = await fetch(`${API_BASE}/products`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error("Ürünler alınamadı");
  return res.json();
}

export async function createProduct(product) {
  const res = await fetch(`${API_BASE}/products`, {
    method: "POST",
    headers: authHeaders(),
    body: JSON.stringify(product),
  });
  if (!res.ok) throw new Error("Ürün oluşturulamadı");
  return res.json();
}

export async function updateProduct(id, product) {
  const res = await fetch(`${API_BASE}/products/${id}`, {
    method: "PUT",
    headers: authHeaders(),
    body: JSON.stringify(product),
  });
  if (!res.ok) throw new Error("Ürün güncellenemedi");
  return res.json();
}

// REVIEWS
export async function getReviews(productId) {
  const res = await fetch(`${API_BASE}/products/${productId}/reviews`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error("Yorumlar alınamadı");
  return res.json();
}

export async function addReview(productId, rating, comment) {
  const res = await fetch(`${API_BASE}/reviews`, {
    method: "POST",
    headers: authHeaders(),
    body: JSON.stringify({ productId, rating, comment }),
  });
  if (!res.ok) throw new Error("Yorum eklenemedi");
  return res.json();
}

export async function updateReview(id, rating, comment) {
  const res = await fetch(`${API_BASE}/reviews/${id}`, {
    method: "PUT",
    headers: authHeaders(),
    body: JSON.stringify({ rating, comment }),
  });
  if (!res.ok) throw new Error("Yorum güncellenemedi");
  return res.json();
}

export async function deleteReview(id) {
  const res = await fetch(`${API_BASE}/reviews/${id}`, {
    method: "DELETE",
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error("Yorum silinemedi");
  return true;
}