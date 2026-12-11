import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { Product, ProductService } from '../../services/product';
import { Category, CategoryService } from '../../services/category';
import { CurrencyPipe } from '@angular/common';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [FormsModule , CurrencyPipe],
  templateUrl: './products.html',
  styleUrl: './products.css'
})
export class Products implements OnInit {

  products: Product[] = [];
  categories: Category[] = [];

  product: Product = this.emptyProduct();

  selectedCategoryId: number | null = null;
  editingId: number | null = null;

  searchName = '';
  searchCategoryId: number | null = null;

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService
  ) {}

  ngOnInit(): void {
    this.loadCategories();
    this.loadProducts();
  }

  emptyProduct(): Product {
    return {
      name: '',
      sku: '',
      description: '',
      unitPrice: 0,
      quantityInStock: 0,
      category: { id: 0 }
    };
  }

  loadCategories(): void {
    this.categoryService.getAllCategories().subscribe({
      next: (data) => {
        this.categories = data;
      },
      error: () => {
        this.errorMessage = 'Unable to load categories.';
      }
    });
  }

  loadProducts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.productService.getAllProducts()
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (data) => {
          this.products = data;
        },
        error: () => {
          this.errorMessage = 'Unable to load products.';
        }
      });
  }

  saveProduct(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.selectedCategoryId) {
      this.errorMessage = 'Please select a category.';
      return;
    }

    if (
      !this.product.name.trim() ||
      !this.product.sku.trim() ||
      this.product.unitPrice < 0 ||
      this.product.quantityInStock < 0
    ) {
      this.errorMessage = 'Please enter valid product details.';
      return;
    }

    const payload: Product = {
      name: this.product.name.trim(),
      sku: this.product.sku.trim(),
      description: this.product.description.trim(),
      unitPrice: Number(this.product.unitPrice),
      quantityInStock: Number(this.product.quantityInStock),
      category: { id: Number(this.selectedCategoryId) }
    };

    this.saving = true;

    const request = this.editingId
      ? this.productService.updateProduct(this.editingId, payload)
      : this.productService.createProduct(payload);

    request.pipe(finalize(() => this.saving = false)).subscribe({
      next: () => {
        this.successMessage = this.editingId
          ? 'Product updated successfully.'
          : 'Product created successfully.';

        this.resetForm();
        this.loadProducts();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to save product. Please check the details.';
      }
    });
  }

  editProduct(item: Product): void {
    this.product = {
      ...item,
      category: { id: item.category.id }
    };

    this.selectedCategoryId = item.category.id;
    this.editingId = item.id!;
    this.successMessage = '';
    this.errorMessage = '';
  }

  deleteProduct(id: number): void {
    if (!confirm('Are you sure you want to delete this product?')) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.productService.deleteProduct(id).subscribe({
      next: () => {
        this.successMessage = 'Product deleted successfully.';
        this.loadProducts();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to delete product.';
      }
    });
  }

  searchProducts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.productService.searchProducts(
      this.searchName,
      this.searchCategoryId ?? undefined
    )
    .pipe(finalize(() => this.loading = false))
    .subscribe({
      next: (data) => {
        this.products = data;
      },
      error: () => {
        this.errorMessage = 'Product search failed.';
      }
    });
  }

  clearSearch(): void {
    this.searchName = '';
    this.searchCategoryId = null;
    this.loadProducts();
  }

  updateStock(item: Product): void {
    const input = prompt(
      `Enter new stock quantity for ${item.name}:`,
      String(item.quantityInStock)
    );

    if (input === null) {
      return;
    }

    const quantity = Number(input);

    if (!Number.isInteger(quantity) || quantity < 0) {
      this.errorMessage = 'Stock quantity must be a non-negative whole number.';
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.productService.updateStock(item.id!, quantity).subscribe({
      next: () => {
        this.successMessage = 'Stock updated successfully.';
        this.loadProducts();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to update stock.';
      }
    });
  }

  resetForm(): void {
    this.product = this.emptyProduct();
    this.selectedCategoryId = null;
    this.editingId = null;
  }

  cancelEdit(): void {
    this.resetForm();
    this.errorMessage = '';
    this.successMessage = '';
  }
}

