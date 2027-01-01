package com.example.bankapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import com.example.bankapp.model.AccountType;
import com.example.bankapp.model.ExpenseCategory;
import com.example.bankapp.service.AccountService;
import com.example.bankapp.model.InvoiceStatus;
import com.example.bankapp.service.InvoiceService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BankappApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountService accountService;

	@Autowired
	private InvoiceService invoiceService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
	}

	@Test
	void localDemoAccountsHaveBalancesAndTransferHistory() {
		var demo = accountService.findAccountByUsername("demo");
		var recipient = accountService.findAccountByUsername("alex");

		assertTrue(passwordEncoder.matches("DemoBank2026!", demo.getPassword()));
		assertEquals(0, new BigDecimal("5925.00").compareTo(demo.getBalance()));
		assertEquals(0, new BigDecimal("1725.00").compareTo(demo.getCheckingBalance()));
		assertEquals(0, new BigDecimal("4200.00").compareTo(demo.getSavingsBalance()));
		assertTrue(accountService.getTransactionHistory(demo).stream()
				.anyMatch(transaction -> transaction.getType().contains("Transfer Out")));
		assertTrue(accountService.getTransactionHistory(recipient).stream()
				.anyMatch(transaction -> transaction.getType().contains("Transfer In")));
	}

	@Test
	void monthlyCashFlowCountsExternalActivityButExcludesInternalTransfers() {
		String username = "cash-flow-test-" + UUID.randomUUID();
		String recipientUsername = "cash-flow-recipient-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.registerAccount(recipientUsername, "test-password");

		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("100.00"));
		account = accountService.findAccountByUsername(username);
		accountService.withdraw(account, AccountType.CHECKING, new BigDecimal("20.00"));
		account = accountService.findAccountByUsername(username);
		accountService.transferBetween(account, AccountType.CHECKING, AccountType.SAVINGS,
				new BigDecimal("10.00"));
		account = accountService.findAccountByUsername(username);
		accountService.transferAmount(account, AccountType.CHECKING, recipientUsername,
				AccountType.CHECKING, new BigDecimal("15.00"));

		var summary = accountService.getCashFlowSummary(accountService.findAccountByUsername(username),
				YearMonth.now());
		assertEquals(0, new BigDecimal("100.00").compareTo(summary.income()));
		assertEquals(0, new BigDecimal("35.00").compareTo(summary.expenses()));
		assertEquals(0, new BigDecimal("65.00").compareTo(summary.net()));
	}

	@Test
	void monthlyExpenseSummaryGroupsWithdrawalsAndExcludesTransfers() {
		String username = "expense-summary-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("100.00"));
		account = accountService.findAccountByUsername(username);
		accountService.withdraw(account, AccountType.CHECKING, new BigDecimal("12.50"), ExpenseCategory.FOOD);
		account = accountService.findAccountByUsername(username);
		accountService.withdraw(account, AccountType.CHECKING, new BigDecimal("7.50"), ExpenseCategory.FOOD);
		account = accountService.findAccountByUsername(username);
		accountService.transferBetween(account, AccountType.CHECKING, AccountType.SAVINGS,
				new BigDecimal("10.00"));

		var expenses = accountService.getMonthlyExpenseSummary(
				accountService.findAccountByUsername(username), YearMonth.now());
		assertEquals(0, new BigDecimal("20.00").compareTo(expenses.get(ExpenseCategory.FOOD)));
		assertEquals(1, expenses.size());
	}

	@Test
	@SuppressWarnings("null")
	void dashboardRendersMonthlyCashFlowSummary() throws Exception {
		String username = "cash-flow-dashboard-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("23.00"));

		mockMvc.perform(get("/dashboard").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Small business cash flow")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Net cash flow")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("23.00</span>")));
	}

	@Test
	void registrationFormIncludesCsrfToken() throws Exception {
		mockMvc.perform(get("/register"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("name=\"_csrf\"")));
	}

	@Test
	void loginPageShowsCenteredFormAndOriginalFooter() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("class=\"login-card\"")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Access your accounts securely.")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Terms of Service")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("LedgerBank, Inc.")))
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains("Everyday banking")));
	}

	@Test
	@SuppressWarnings("null")
	void seededDemoAccountCanLogIn() throws Exception {
		mockMvc.perform(post("/login")
					.with(csrf())
					.param("username", "demo")
					.param("password", "DemoBank2026!"))
				.andExpect(status().is3xxRedirection())
				.andExpect(result -> assertEquals("/dashboard", result.getResponse().getRedirectedUrl()));
	}

	@Test
	void sharedStylesheetIsAvailableBeforeAuthentication() throws Exception {
		mockMvc.perform(get("/css/ledgerbank.css"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("--ledger-blue")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("/images/wallpaper.jpg")));

		mockMvc.perform(get("/css/dashboard.css"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains(".dashboard-container")));
	}

	@Test
	void passwordChangeRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/credentials"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/credentials"))
				.andExpect(status().isForbidden());
	}

	@Test
	void passwordChangeRequiresCurrentPassword() {
		String username = "password-test-" + UUID.randomUUID();
		accountService.registerAccount(username, "old-password");

		assertThrows(IllegalArgumentException.class, () -> accountService.changePassword(
				username, "incorrect-password", "new-password", "new-password"));
		accountService.changePassword(username, "old-password", "new-password", "new-password");

		assertTrue(passwordEncoder.matches("new-password",
				accountService.findAccountByUsername(username).getPassword()));
	}

	@Test
	@SuppressWarnings("null")
	void failedWithdrawalRendersCurrentAccountBalances() throws Exception {
		String username = "withdrawal-test-" + UUID.randomUUID();
		accountService.registerAccount(username, "test-password");

		mockMvc.perform(post("/withdraw")
					.with(user(username).authorities(() -> "USER"))
					.with(csrf())
					.param("amount", "1.00")
					.param("accountType", "CHECKING"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains(">0.00</span>")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Insufficient funds")));
	}

	@Test
	@SuppressWarnings("null")
	void transactionHistoryDisplaysDepositsAsCredits() throws Exception {
		String username = "history-test-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("10.00"));

		mockMvc.perform(get("/transactions").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("+$10.00")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("amount-credit")));
	}

	@Test
	@SuppressWarnings("null")
	void withdrawalCategoryAppearsInDashboardSummaryAndHistory() throws Exception {
		String username = "expense-category-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("50.00"));

		mockMvc.perform(post("/withdraw")
					.with(user(username).authorities(() -> "USER"))
					.with(csrf())
					.param("amount", "12.50")
					.param("accountType", "CHECKING")
					.param("category", "FOOD"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/dashboard").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Spending by category")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("$<span>12.50</span>")));

		mockMvc.perform(get("/transactions").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Food &amp; dining")));
	}

	@Test
	@SuppressWarnings("null")
	void invoiceCanBeCreatedAndMarkedPaidWithoutChangingAccountBalance() throws Exception {
		String username = "invoice-owner-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		accountService.deposit(account, AccountType.CHECKING, new BigDecimal("125.00"));
		LocalDate invoiceDate = LocalDate.now();
		LocalDate dueDate = invoiceDate.plusDays(14);

		mockMvc.perform(post("/invoices")
					.with(user(username).authorities(() -> "USER"))
					.with(csrf())
					.param("clientName", "Acme Studio")
					.param("description", "Design services")
					.param("amount", "250.00")
					.param("invoiceDate", invoiceDate.toString())
					.param("dueDate", dueDate.toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(result -> assertEquals("/invoices", result.getResponse().getRedirectedUrl()));

		var invoice = invoiceService.getInvoices(account).get(0);
		assertEquals(InvoiceStatus.OPEN, invoice.getStatus());
		mockMvc.perform(get("/invoices").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Acme Studio")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("INV-" + invoice.getId())))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Open")));

		mockMvc.perform(post("/invoices/" + invoice.getId() + "/mark-paid")
					.with(user(username).authorities(() -> "USER"))
					.with(csrf()))
				.andExpect(status().is3xxRedirection());

		assertEquals(InvoiceStatus.PAID, invoiceService.getInvoices(account).get(0).getStatus());
		assertEquals(0, new BigDecimal("125.00")
				.compareTo(accountService.findAccountByUsername(username).getBalance()));
		assertEquals(1, accountService.getTransactionHistory(account).size());
	}

	@Test
	@SuppressWarnings("null")
	void invoicesArePrivateToTheirOwnerAndRejectInvalidDates() throws Exception {
		String ownerUsername = "invoice-private-owner-" + UUID.randomUUID();
		String otherUsername = "invoice-private-other-" + UUID.randomUUID();
		var owner = accountService.registerAccount(ownerUsername, "test-password");
		var other = accountService.registerAccount(otherUsername, "test-password");
		LocalDate invoiceDate = LocalDate.now();
		var invoice = invoiceService.createInvoice(owner, "Private Client", "Consulting",
				new BigDecimal("75.00"), invoiceDate, invoiceDate.plusDays(5));

		mockMvc.perform(get("/invoices").with(user(otherUsername).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains("Private Client")));

		mockMvc.perform(post("/invoices/" + invoice.getId() + "/mark-paid")
					.with(user(otherUsername).authorities(() -> "USER"))
					.with(csrf()))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Invoice not found")));
		assertEquals(InvoiceStatus.OPEN, invoiceService.getInvoices(owner).get(0).getStatus());

		mockMvc.perform(post("/invoices")
					.with(user(otherUsername).authorities(() -> "USER"))
					.with(csrf())
					.param("clientName", "Client")
					.param("description", "Service")
					.param("amount", "10.00")
					.param("invoiceDate", invoiceDate.toString())
					.param("dueDate", invoiceDate.minusDays(1).toString()))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Due date must be on or after the invoice date")));
		assertTrue(invoiceService.getInvoices(other).isEmpty());
	}

	@Test
	@SuppressWarnings("null")
	void overdueInvoicesCanBeMarkedPaid() throws Exception {
		String username = "invoice-overdue-" + UUID.randomUUID();
		var account = accountService.registerAccount(username, "test-password");
		LocalDate dueDate = LocalDate.now().minusDays(1);
		var invoice = invoiceService.createInvoice(account, "Late Client", "Past-due service",
				new BigDecimal("45.00"), dueDate.minusDays(14), dueDate);

		mockMvc.perform(get("/invoices").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Overdue")));

		mockMvc.perform(post("/invoices/" + invoice.getId() + "/mark-paid")
					.with(user(username).authorities(() -> "USER"))
					.with(csrf()))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(get("/invoices").with(user(username).authorities(() -> "USER")))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Paid")))
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains(">Overdue</span>")));
	}

	@Test
	@SuppressWarnings("null")
	void transactionHistoryFiltersBySearchTypeAndInclusiveDateRange() throws Exception {
		String username = "filter-test-" + UUID.randomUUID();
		accountService.registerAccount(username, "test-password");
		accountService.deposit(accountService.findAccountByUsername(username), AccountType.CHECKING,
				new BigDecimal("20.00"));
		accountService.deposit(accountService.findAccountByUsername(username), AccountType.SAVINGS,
				new BigDecimal("30.00"));
		accountService.withdraw(accountService.findAccountByUsername(username), AccountType.CHECKING,
				new BigDecimal("5.00"));
		String today = LocalDate.now().toString();

		mockMvc.perform(get("/transactions")
					.with(user(username).authorities(() -> "USER"))
					.param("q", "Checking")
					.param("type", "DEPOSIT")
					.param("fromDate", today)
					.param("toDate", today))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("Deposit to Checking")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("1 transaction")))
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains("1 transactions")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("name=\"q\"")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("value=\"Checking\"")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("name=\"fromDate\"")))
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString().contains("value=\"" + today + "\"")))
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains("Deposit to Savings")))
				.andExpect(result -> assertTrue(!result.getResponse().getContentAsString().contains("Withdrawal from Checking")));
	}

	@Test
	@SuppressWarnings("null")
	void transactionHistoryExplainsInvalidDateRange() throws Exception {
		String username = "date-filter-test-" + UUID.randomUUID();
		accountService.registerAccount(username, "test-password");

		mockMvc.perform(get("/transactions")
					.with(user(username).authorities(() -> "USER"))
					.param("fromDate", "2026-10-20")
					.param("toDate", "2026-10-19"))
				.andExpect(status().isOk())
				.andExpect(result -> assertTrue(result.getResponse().getContentAsString()
						.contains("Start date must be on or before end date.")));
	}

}
