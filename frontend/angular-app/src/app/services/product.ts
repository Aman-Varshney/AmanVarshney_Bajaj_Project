import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Product {
  id?: number;
  name: string;
  sku: string;
  description: string;
  unitPrice: number;
  quantityInStock: number;
  category: {
    id: number;
    name?: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  private readonly apiUrl =
    'http://localhost:8080/inventory-service/api/products';

  constructor(private http: HttpClient) {}

  // Get all products
  getAllProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.apiUrl);
  }

  // Get product by ID
  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/${id}`);
  }

  // Create product
  createProduct(product: Product): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, product);
  }

  // Update product
  updateProduct(id: number, product: Product): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, product);
  }

  // Delete product
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Search products by name and/or category
  searchProducts(
    name?: string,
    categoryId?: number
  ): Observable<Product[]> {

    let params: any = {};

    if (name && name.trim()) {
      params.name = name.trim();
    }

    if (categoryId) {
      params.categoryId = categoryId;
    }

    return this.http.get<Product[]>(`${this.apiUrl}/search`, {
      params
    });
  }

  // Update stock quantity
  updateStock(id: number, quantity: number): Observable<Product> {
    return this.http.patch<Product>(
      `${this.apiUrl}/${id}/stock`,
      null,
      {
        params: { quantity }
      }
    );
  }
}

