export function createProductItem(product, onSelect) {
  const btn = document.createElement("button");
  btn.className =
    "w-full text-left px-3 py-2 border rounded hover:bg-slate-50 text-sm";
  btn.innerHTML = `
    <div class="flex justify-between items-center">
      <span class="font-medium text-slate-800">${product.name}</span>
      <span class="text-xs text-slate-500">
        ${product.category || ""}${product.averageRating != null ? ` · ⭐ ${product.averageRating.toFixed(1)} (${product.reviewCount || 0})` : ""}
      </span>
    </div>
  `;
  btn.addEventListener("click", () => onSelect(product));
  return btn;
}

export function createReviewItem(review, actions = {}) {
  const div = document.createElement("div");
  div.className = "border rounded px-3 py-2";

  const canEdit = typeof actions.onEdit === "function";
  const canDelete = typeof actions.onDelete === "function";

  div.innerHTML = `
    <div class="flex items-center justify-between mb-1">
      <span class="text-xs text-amber-500 font-medium">
        ${"★".repeat(review.rating || 0)}${"☆".repeat(5 - (review.rating || 0))}
      </span>
      <span class="text-xs text-slate-500">
        ${review.username || "Anonim"}
      </span>
    </div>
    <p class="text-sm text-slate-800 mb-2">${review.comment}</p>
    ${
      canEdit || canDelete
        ? `<div class="flex gap-2 justify-end">
            ${
              canEdit
                ? '<button data-action="edit" class="text-xs text-blue-600 hover:underline">Düzenle</button>'
                : ""
            }
            ${
              canDelete
                ? '<button data-action="delete" class="text-xs text-red-600 hover:underline">Sil</button>'
                : ""
            }
          </div>`
        : ""
    }
  `;

  if (canEdit || canDelete) {
    const editBtn = div.querySelector('button[data-action="edit"]');
    const deleteBtn = div.querySelector('button[data-action="delete"]');
    if (editBtn && actions.onEdit) {
      editBtn.addEventListener("click", (e) => {
        e.preventDefault();
        actions.onEdit(review);
      });
    }
    if (deleteBtn && actions.onDelete) {
      deleteBtn.addEventListener("click", (e) => {
        e.preventDefault();
        actions.onDelete(review);
      });
    }
  }

  return div;
}