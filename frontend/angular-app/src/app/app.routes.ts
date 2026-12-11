import { Routes } from '@angular/router';

import { Categories } from './pages/categories/categories';
import { Products } from './pages/products/products';
import { WorkOrders } from './pages/work-orders/work-orders';
import { Users } from './pages/users/users';
import { Dashboard } from './pages/dashboard/dashboard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    component: Dashboard
  },
  {
    path: 'categories',
    component: Categories
  },
  {
    path: 'products',
    component: Products
  },
  {
    path: 'work-orders',
    component: WorkOrders
  },
  {
    path: 'users',
    component: Users
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];

