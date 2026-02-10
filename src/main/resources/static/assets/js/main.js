import {
  login,
  setToken,
  loadTokenFromStorage,
  getProducts,
  getReviews,
  addReview,
  createProduct,
  updateProduct,
  updateReview,
  deleteReview,
} from "./api.js";
import { createProductItem, createReviewItem } from "./components.js";

let selectedProduct = null;
let editingReviewId = null;
let editingProductId = null;
let currentUser = null;
let productsCache = [];

function isAdmin() {
  return currentUser && currentUser.role === "ADMIN";
}

function loadCurrentUserFromStorage() {
  const raw = localStorage.getItem("currentUser");
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

function saveCurrentUser(user) {
  currentUser = user;
  localStorage.setItem("currentUser", JSON.stringify(user));
}

document.addEventListener("DOMContentLoaded", async () => {
  const loginForm = document.getElementById("login-form");
  const loginMessage = document.getElementById("login-message");
  const userInfo = document.getElementById("user-info");
  const logoutBtn = document.getElementById("logout-btn");

  const productList = document.getElementById("product-list");
  const productDetail = document.getElementById("product-detail");
  const productCount = document.getElementById("product-count");
  const adminProductSection = document.getElementById("admin-product-section");
  const productForm = document.getElementById("product-form");
  const productFormMessage = document.getElementById("product-form-message");
  const productNewBtn = document.getElementById("product-new-btn");

  const reviewList = document.getElementById("review-list");
  const reviewForm = document.getElementById("review-form");

  // Sayfa açıldığında token ve user bilgilerini yükle
  const token = loadTokenFromStorage();
  currentUser = loadCurrentUserFromStorage();
  if (token && currentUser) {
    userInfo.textContent = `Giriş yapıldı: ${currentUser.username} (${currentUser.role})`;
    logoutBtn.classList.remove("hidden");
    if (isAdmin()) {
      adminProductSection.classList.remove("hidden");
    }
  }

  logoutBtn.addEventListener("click", (e) => {
    e.preventDefault();
    localStorage.removeItem("accessToken");
    localStorage.removeItem("currentUser");
    currentUser = null;
    selectedProduct = null;
    editingProductId = null;
    editingReviewId = null;
    userInfo.textContent = "Giriş yapılmadı";
    logoutBtn.classList.add("hidden");
    adminProductSection.classList.add("hidden");
    productDetail.innerHTML =
      '<p class="text-xs text-slate-400">Bir ürün seçtiğinizde detaylar burada görünecek.</p>';
    reviewList.innerHTML = "";
  });

  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    loginMessage.textContent = "";
    const formData = new FormData(loginForm);
    const username = formData.get("username");
    const password = formData.get("password");

    try {
      const result = await login(username, password);
      setToken(result.token);
      const user = {
        username: result.username || username,
        role: result.role || "USER",
      };
      saveCurrentUser(user);
      userInfo.textContent = `Giriş yapıldı: ${user.username} (${user.role})`;
      loginMessage.classList.remove("text-red-500");
      loginMessage.classList.add("text-emerald-600");
      loginMessage.textContent = "Giriş başarılı";
      logoutBtn.classList.remove("hidden");
      if (isAdmin()) {
        adminProductSection.classList.remove("hidden");
      }
      await loadProducts();
    } catch (err) {
      loginMessage.classList.remove("text-emerald-600");
      loginMessage.classList.add("text-red-500");
      loginMessage.textContent = err.message;
    }
  });

  async function loadProducts() {
    productList.innerHTML = "Yükleniyor...";
    try {
      const products = await getProducts();
      productsCache = products;
      productList.innerHTML = "";
      productCount.textContent = `${products.length} ürün`;
      products.forEach((p) => {
        const item = createProductItem(p, async (prod) => {
          selectedProduct = prod;
          renderProductDetail(prod);
          if (isAdmin()) {
            fillProductFormForEdit(prod);
          }
          await loadReviews(prod.id);
        });
        productList.appendChild(item);
      });
    } catch (err) {
      productList.textContent = err.message;
      productCount.textContent = "";
    }
  }

  function renderProductDetail(product) {
    productDetail.innerHTML = `
      <h3 class="text-sm font-semibold text-slate-800 mb-1">${product.name}</h3>
      <p class="text-xs text-slate-500 mb-2">
        ${product.category || "Kategori yok"} ·
        Fiyat: ${product.price != null ? product.price + " ₺" : "-"}
      </p>
      <p class="text-sm text-slate-700 mb-2">
        ${product.description || "Açıklama girilmemiş."}
      </p>
      <p class="text-xs text-slate-500">
        Ortalama Puan: ${
          product.averageRating != null
            ? product.averageRating.toFixed(1)
            : "-"
        } (${product.reviewCount || 0} yorum)
      </p>
    `;
  }

  async function loadReviews(productId) {
    reviewList.innerHTML = "Yükleniyor...";
    try {
      const reviews = await getReviews(productId);
      reviewList.innerHTML = "";
      reviews.forEach((r) => {
        const canModify =
          currentUser &&
          (currentUser.username === r.username || currentUser.role === "ADMIN");
        const node = createReviewItem(r, {
          onEdit: canModify
            ? (review) => {
                startEditReview(review);
              }
            : null,
          onDelete: canModify
            ? async (review) => {
                await handleDeleteReview(review);
              }
            : null,
        });
        reviewList.appendChild(node);
      });
    } catch (err) {
      reviewList.textContent = err.message;
    }
  }

  function startEditReview(review) {
    if (!reviewForm) return;
    editingReviewId = review.id;
    const ratingSelect = reviewForm.querySelector('select[name="rating"]');
    const commentTextarea = reviewForm.querySelector('textarea[name="comment"]');
    if (ratingSelect) ratingSelect.value = String(review.rating || 5);
    if (commentTextarea) commentTextarea.value = review.comment || "";
  }

  async function handleDeleteReview(review) {
    if (!confirm("Bu yorumu silmek istediğinize emin misiniz?")) return;
    try {
      await deleteReview(review.id);
      if (selectedProduct) {
        await loadReviews(selectedProduct.id);
      }
    } catch (err) {
      alert(err.message);
    }
  }

  reviewForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!selectedProduct) {
      alert("Önce bir ürün seçmelisiniz.");
      return;
    }
    const formData = new FormData(reviewForm);
    const rating = parseInt(formData.get("rating"), 10);
    const comment = formData.get("comment");
    if (!comment || comment.length < 10) {
      alert("Yorum en az 10 karakter olmalıdır.");
      return;
    }
    try {
      if (editingReviewId) {
        await updateReview(editingReviewId, rating, comment);
      } else {
        await addReview(selectedProduct.id, rating, comment);
      }
      reviewForm.reset();
      editingReviewId = null;
      await loadReviews(selectedProduct.id);
    } catch (err) {
      alert(err.message);
    }
  });

  function resetProductForm() {
    editingProductId = null;
    productForm.reset();
    productFormMessage.textContent = "";
  }

  function fillProductFormForEdit(product) {
    editingProductId = product.id;
    productForm.name.value = product.name || "";
    productForm.description.value = product.description || "";
    productForm.category.value = product.category || "";
    productForm.price.value = product.price != null ? product.price : "";
    productFormMessage.textContent = "";
  }

  productNewBtn.addEventListener("click", (e) => {
    e.preventDefault();
    resetProductForm();
  });

  productForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!isAdmin()) {
      productFormMessage.textContent = "Bu işlem için ADMIN yetkisi gerekir.";
      return;
    }
    productFormMessage.textContent = "";
    const formData = new FormData(productForm);
    const payload = {
      name: formData.get("name"),
      description: formData.get("description"),
      category: formData.get("category"),
      price: formData.get("price") ? Number(formData.get("price")) : null,
    };
    if (!payload.name || !payload.price) {
      productFormMessage.textContent = "Ürün adı ve fiyat zorunludur.";
      return;
    }

    try {
      if (editingProductId) {
        await updateProduct(editingProductId, payload);
      } else {
        await createProduct(payload);
      }
      resetProductForm();
      await loadProducts();
    } catch (err) {
      productFormMessage.textContent = err.message;
    }
  });

  // Uygulama açılışında ürünleri yükle (auth gerekmiyorsa)
  try {
    await loadProducts();
  } catch (_) {}
});