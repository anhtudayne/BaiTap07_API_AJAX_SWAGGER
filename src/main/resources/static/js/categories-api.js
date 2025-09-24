// Categories API JavaScript
class CategoriesAPI {
    constructor() {
        this.baseURL = '/api/categories';
        this.currentPage = 0;
        this.pageSize = 10;
        this.currentKeyword = '';
        this.init();
    }

    init() {
        this.bindEvents();
        this.loadCategories();
    }

    bindEvents() {
        // Search events
        document.getElementById('searchBtn').addEventListener('click', () => this.search());
        document.getElementById('searchInput').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.search();
        });
        document.getElementById('clearBtn').addEventListener('click', () => this.clearSearch());

        // Add button
        document.getElementById('addBtn').addEventListener('click', () => this.showAddModal());

        // Page size change
        document.getElementById('pageSizeSelect').addEventListener('change', (e) => {
            this.pageSize = parseInt(e.target.value);
            this.currentPage = 0;
            this.loadCategories();
        });

        // Modal events
        document.getElementById('closeModal').addEventListener('click', () => this.hideModal());
        document.getElementById('cancelBtn').addEventListener('click', () => this.hideModal());
        document.getElementById('categoryForm').addEventListener('submit', (e) => this.handleFormSubmit(e));

        // Delete modal events
        document.getElementById('closeDeleteModal').addEventListener('click', () => this.hideDeleteModal());
        document.getElementById('cancelDeleteBtn').addEventListener('click', () => this.hideDeleteModal());
        document.getElementById('confirmDeleteBtn').addEventListener('click', () => this.confirmDelete());

        // Close modal when clicking outside
        document.getElementById('categoryModal').addEventListener('click', (e) => {
            if (e.target.id === 'categoryModal') this.hideModal();
        });
        document.getElementById('deleteModal').addEventListener('click', (e) => {
            if (e.target.id === 'deleteModal') this.hideDeleteModal();
        });
    }

    async loadCategories() {
        this.showLoading();
        try {
            const params = new URLSearchParams({
                page: this.currentPage,
                size: this.pageSize
            });
            
            if (this.currentKeyword) {
                params.append('q', this.currentKeyword);
            }

            const response = await fetch(`${this.baseURL}?${params}`);
            const data = await response.json();

            if (data.success) {
                this.renderTable(data.data.categories);
                this.renderPagination(data.data.pagination);
                this.hideMessage();
            } else {
                this.showMessage(data.message, 'error');
            }
        } catch (error) {
            this.showMessage('Lỗi khi tải dữ liệu: ' + error.message, 'error');
        } finally {
            this.hideLoading();
        }
    }

    renderTable(categories) {
        const tbody = document.getElementById('categoriesTableBody');
        tbody.innerHTML = '';

        if (categories.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: #6b7280;">Không có dữ liệu</td></tr>';
            return;
        }

        categories.forEach(category => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${category.id}</td>
                <td>${this.escapeHtml(category.name)}</td>
                <td>${this.escapeHtml(category.description || '')}</td>
                <td><span class="status-badge ${category.status.toLowerCase()}">${category.status}</span></td>
                <td>
                    ${category.imageUrl ? `<img src="${category.imageUrl}" alt="img" class="thumb" />` : ''}
                </td>
                <td>${this.formatDate(category.createdAt)}</td>
                <td>
                    <button class="btn-link" onclick="categoriesAPI.showEditModal(${category.id})">Sửa</button>
                    <button class="btn-link danger" onclick="categoriesAPI.showDeleteModal(${category.id}, '${this.escapeHtml(category.name)}')">Xóa</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    }

    renderPagination(pagination) {
        const container = document.getElementById('paginationContainer');
        container.innerHTML = '';

        if (pagination.totalPages <= 1) return;

        // Previous button
        if (pagination.hasPrevious) {
            const prevBtn = document.createElement('button');
            prevBtn.className = 'btn';
            prevBtn.textContent = '« Trước';
            prevBtn.onclick = () => this.goToPage(pagination.currentPage - 1);
            container.appendChild(prevBtn);
        }

        // Page info
        const pageInfo = document.createElement('span');
        pageInfo.textContent = `Trang ${pagination.currentPage + 1}/${pagination.totalPages}`;
        container.appendChild(pageInfo);

        // Next button
        if (pagination.hasNext) {
            const nextBtn = document.createElement('button');
            nextBtn.className = 'btn';
            nextBtn.textContent = 'Sau »';
            nextBtn.onclick = () => this.goToPage(pagination.currentPage + 1);
            container.appendChild(nextBtn);
        }
    }

    search() {
        this.currentKeyword = document.getElementById('searchInput').value.trim();
        this.currentPage = 0;
        this.loadCategories();
    }

    clearSearch() {
        document.getElementById('searchInput').value = '';
        this.currentKeyword = '';
        this.currentPage = 0;
        this.loadCategories();
    }

    goToPage(page) {
        this.currentPage = page;
        this.loadCategories();
    }

    showAddModal() {
        document.getElementById('modalTitle').textContent = 'Thêm Danh mục';
        document.getElementById('categoryForm').reset();
        document.getElementById('categoryId').value = '';
        this.clearFormErrors();
        this.showModal();
    }

    async showEditModal(id) {
        this.showLoading();
        try {
            const response = await fetch(`${this.baseURL}/${id}`);
            const data = await response.json();

            if (data.success) {
                const category = data.data;
                document.getElementById('modalTitle').textContent = 'Cập nhật Danh mục';
                document.getElementById('categoryId').value = category.id;
                document.getElementById('categoryName').value = category.name;
                document.getElementById('categoryDescription').value = category.description || '';
                document.getElementById('categoryStatus').value = category.status;
                document.getElementById('categoryImageUrl').value = category.imageUrl || '';
                this.clearFormErrors();
                this.showModal();
            } else {
                this.showMessage(data.message, 'error');
            }
        } catch (error) {
            this.showMessage('Lỗi khi tải dữ liệu: ' + error.message, 'error');
        } finally {
            this.hideLoading();
        }
    }

    showDeleteModal(id, name) {
        this.deleteId = id;
        document.getElementById('deleteItemName').textContent = name;
        this.showDeleteModalElement();
    }

    async handleFormSubmit(e) {
        e.preventDefault();
        this.clearFormErrors();

        const id = document.getElementById('categoryId').value;
        const categoryData = {
            name: document.getElementById('categoryName').value.trim(),
            description: document.getElementById('categoryDescription').value.trim(),
            status: document.getElementById('categoryStatus').value,
            imageUrl: document.getElementById('categoryImageUrl').value.trim()
        };

        this.showLoading();
        try {
            let response;
            if (id) {
                // Update
                response = await fetch(`${this.baseURL}/${id}`, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(categoryData)
                });
            } else {
                // Create
                response = await fetch(this.baseURL, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(categoryData)
                });
            }

            const data = await response.json();

            if (data.success) {
                this.showMessage(data.message, 'success');
                this.hideModal();
                this.loadCategories();
            } else {
                if (data.errors) {
                    this.showFormErrors(data.errors);
                } else {
                    this.showMessage(data.message, 'error');
                }
            }
        } catch (error) {
            this.showMessage('Lỗi khi lưu dữ liệu: ' + error.message, 'error');
        } finally {
            this.hideLoading();
        }
    }

    async confirmDelete() {
        if (!this.deleteId) return;

        this.showLoading();
        try {
            const response = await fetch(`${this.baseURL}/${this.deleteId}`, {
                method: 'DELETE'
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage(data.message, 'success');
                this.hideDeleteModal();
                this.loadCategories();
            } else {
                this.showMessage(data.message, 'error');
            }
        } catch (error) {
            this.showMessage('Lỗi khi xóa dữ liệu: ' + error.message, 'error');
        } finally {
            this.hideLoading();
            this.deleteId = null;
        }
    }

    showModal() {
        document.getElementById('categoryModal').classList.remove('hidden');
        document.body.style.overflow = 'hidden';
    }

    hideModal() {
        document.getElementById('categoryModal').classList.add('hidden');
        document.body.style.overflow = 'auto';
    }

    showDeleteModalElement() {
        document.getElementById('deleteModal').classList.remove('hidden');
        document.body.style.overflow = 'hidden';
    }

    hideDeleteModal() {
        document.getElementById('deleteModal').classList.add('hidden');
        document.body.style.overflow = 'auto';
    }

    showLoading() {
        document.getElementById('loading').classList.remove('hidden');
    }

    hideLoading() {
        document.getElementById('loading').classList.add('hidden');
    }

    showMessage(message, type = 'info') {
        const messageEl = document.getElementById('message');
        messageEl.textContent = message;
        messageEl.className = `message ${type}`;
        messageEl.classList.remove('hidden');
        
        // Auto hide after 5 seconds
        setTimeout(() => {
            this.hideMessage();
        }, 5000);
    }

    hideMessage() {
        document.getElementById('message').classList.add('hidden');
    }

    showFormErrors(errors) {
        errors.forEach(error => {
            const [field, message] = error.split(': ');
            const errorEl = document.getElementById(field + 'Error');
            if (errorEl) {
                errorEl.textContent = message;
                errorEl.style.display = 'block';
            }
        });
    }

    clearFormErrors() {
        const errorElements = document.querySelectorAll('.error-text');
        errorElements.forEach(el => {
            el.textContent = '';
            el.style.display = 'none';
        });
    }

    escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    formatDate(dateString) {
        if (!dateString) return '';
        const date = new Date(dateString);
        return date.toLocaleString('vi-VN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
        });
    }
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.categoriesAPI = new CategoriesAPI();
});
