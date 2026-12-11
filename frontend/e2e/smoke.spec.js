import { expect, test } from '@playwright/test';

// Requires the backend running on :8080. Exercise E4 (tester) adds 3 full flows.
test('shows the ticket list', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'TicketFlow' })).toBeVisible();
  await expect(page.getByTestId('ticket-1')).toBeVisible();
});
