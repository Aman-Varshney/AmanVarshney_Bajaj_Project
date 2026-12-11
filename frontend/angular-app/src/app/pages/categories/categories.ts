import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  Category,
  CategoryService
} from '../../services/category';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-categories',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './categories.html',
  styleUrl: './categories.css'
})
export class Categories implements OnInit {

  categories: Category[] = [];

  category: Category = {
    name: '',
    description: ''
  };

  editingId: number | null = null;

  loading = false;
  saving = false;
  errorMessage = '';
  successMessage = '';

  constructor(private categoryService: CategoryService) {}

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
  this.loading = true;
  this.errorMessage = '';

  console.log('Loading started:', this.loading);

  this.categoryService.getAllCategories()
    .pipe(
      finalize(() => {
        this.loading = false;
        console.log('Loading finished:', this.loading);
      })
    )
    .subscribe({
      next: (data) => {
        this.categories = data;
        console.log('Categories received:', data);
      },
      error: (error) => {
        console.error('Error loading categories:', error);

        this.errorMessage =
          error.error?.message ||
          'Unable to load categories. Please check the backend services.';
      }
    });
}

  saveCategory(): void {

    if (!this.category.name.trim()) {
      this.errorMessage = 'Category name is required.';
      return;
    }

    const payload: Category = {
      name: this.category.name.trim(),
      description: this.category.description.trim()
    };

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    const request = this.editingId === null
      ? this.categoryService.createCategory(payload)
      : this.categoryService.updateCategory(
          this.editingId,
          payload
        );

    request.subscribe({
      next: () => {
        this.successMessage = this.editingId === null
          ? 'Category created successfully!'
          : 'Category updated successfully!';

        this.resetForm();
        this.loadCategories();
        this.saving = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message ||
          error.error?.error ||
          'Unable to save category. Please try again.';

        this.saving = false;
      }
    });
  }

  editCategory(category: Category): void {
    this.editingId = category.id!;

    this.category = {
      name: category.name,
      description: category.description || ''
    };

    this.errorMessage = '';
    this.successMessage = '';
  }

  deleteCategory(category: Category): void {

    if (!confirm(
      `Are you sure you want to delete "${category.name}"?`
    )) {
      return;
    }

    this.categoryService.deleteCategory(category.id!).subscribe({
      next: () => {
        this.successMessage = 'Category deleted successfully!';
        this.loadCategories();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message ||
          'Unable to delete category.';
      }
    });
  }

  resetForm(): void {
    this.category = {
      name: '',
      description: ''
    };

    this.editingId = null;
  }
}

