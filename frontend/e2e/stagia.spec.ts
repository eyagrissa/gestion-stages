import { test, expect } from '@playwright/test';

test.beforeEach(async ({ page }) => {
  await page.route(/http:\/\/(localhost|127\.0\.0\.1):8080\/.*/, async route => {
    const url = route.request().url().replace(':8080', ':8081');
    await route.continue({ url });
  });
});

for (const viewport of [
  { name: 'mobile', width: 375, height: 812 },
  { name: 'tablet', width: 768, height: 1024 },
  { name: 'desktop', width: 1366, height: 768 },
]) {
  test(`landing and login responsive at ${viewport.name}`, async ({ page }) => {
    await page.setViewportSize(viewport);
    await page.goto('/');
    await expect(page).toHaveTitle(/STAGIA|Gestion/i);
    const landingOverflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
    expect(landingOverflow).toBe(false);

    await page.goto('/login');
    await expect(page.locator('h2')).toBeVisible();
    const loginOverflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
    expect(loginOverflow).toBe(false);
  });
}

test('role guard redirects unauthenticated private route', async ({ page }) => {
  await page.goto('/student/dashboard');
  await expect(page).toHaveURL(/\/login$/);
});

test('student login redirects to a protected profile', async ({ page }) => {
  await page.goto('/login');
  await page.locator('#email').fill('student.e2e@stagia.test');
  await page.locator('#password').fill('Password123!');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/student\/profile$/, { timeout: 10000 });
  await expect(page.getByText('Mon profil étudiant')).toBeVisible();
});

test('student catalog loads real offer and responds to search', async ({ page }) => {
  await page.goto('/login');
  await page.locator('#email').fill('student.e2e@stagia.test');
  await page.locator('#password').fill('Password123!');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/student\/profile$/, { timeout: 10000 });
  await page.goto('/student/catalog');
  await expect(page.getByText('Catalogue des offres')).toBeVisible({ timeout: 10000 });
  await page.locator('input[placeholder="Mot-clé"]').fill('Java');
  await page.getByRole('button', { name: 'Rechercher' }).click();
  await expect(page.getByText('Stage Java E2E')).toBeVisible({ timeout: 10000 });
});
