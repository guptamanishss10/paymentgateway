import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { PaymentService } from '../../services/payment.service';

@Component({
  selector: 'app-create-payment',
  templateUrl: './create-payment.component.html',
  styleUrls: ['./create-payment.component.css']
})
export class CreatePaymentComponent {
  amount: number | null = null;
  description = '';
  loading = false;
  error = '';

  constructor(
    private paymentService: PaymentService,
    private router: Router
  ) {}

  onSubmit(): void {
    if (!this.amount || this.amount <= 0) {
      this.error = 'Please enter a valid amount';
      return;
    }

    this.loading = true;
    this.error = '';

    this.paymentService.createPayment({
      amount: this.amount,
      description: this.description
    }).subscribe({
      next: (response) => {
        this.router.navigate(['/payment', response.referenceId]);
      },
      error: (err) => {
        this.error = err.error?.error || 'Failed to create payment request';
        this.loading = false;
      }
    });
  }
}

