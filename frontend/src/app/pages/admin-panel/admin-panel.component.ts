import { Component } from '@angular/core';
import { AdminService, ReconciliationResult } from '../../services/admin.service';
import { PaymentService } from '../../services/payment.service';

@Component({
  selector: 'app-admin-panel',
  templateUrl: './admin-panel.component.html',
  styleUrls: ['./admin-panel.component.css']
})
export class AdminPanelComponent {
  referenceId = '';
  selectedFile: File | null = null;
  loading = false;
  error = '';
  success = '';
  reconciliationResult: ReconciliationResult | null = null;

  constructor(
    private adminService: AdminService,
    private paymentService: PaymentService
  ) {}

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
    }
  }

  onManualVerification(): void {
    if (!this.referenceId) {
      this.error = 'Please enter a reference ID';
      return;
    }

    this.loading = true;
    this.error = '';
    this.success = '';

    this.paymentService.verifyPayment({
      referenceId: this.referenceId
    }).subscribe({
      next: () => {
        this.success = 'Payment verified successfully!';
        this.referenceId = '';
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.error || 'Failed to verify payment';
        this.loading = false;
      }
    });
  }

  onFileUpload(): void {
    if (!this.selectedFile) {
      this.error = 'Please select a CSV file';
      return;
    }

    this.loading = true;
    this.error = '';
    this.success = '';

    this.adminService.uploadBankStatement(this.selectedFile).subscribe({
      next: (result) => {
        this.reconciliationResult = result;
        this.success = `Processed ${result.totalTransactions} transactions. ${result.matchedCount} matched, ${result.unmatchedCount} unmatched.`;
        this.selectedFile = null;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.error || 'Failed to process CSV file';
        this.loading = false;
      }
    });
  }
}

