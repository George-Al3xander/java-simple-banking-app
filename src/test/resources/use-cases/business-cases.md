# UC-3: Acquire balance
### Primary actor: User
### Preconditions: User is authenticated
### Basic Flow:
1. User requests to acquire balance
2. System displays current balance

---

# UC-4: Deposit money
### Preconditions: User is authenticated
### Primary actor: User
### Basic Flow:
1. User requests to deposit N amount of money
2. System adds money to the balance
3. System display success message

---

# UC-5: Withdraw money
### Primary actor: User
### Preconditions: User is authenticated
### Basic Flow:
1. User requests to withdraw N amount of money
2. System subtracts money from the current balance
3. System display success 

### Alternative Flows:
1a. Withdrawal amount is greater than the current balance
1. System displays error message

2a. Current balance is zero:
1. System displays error message


