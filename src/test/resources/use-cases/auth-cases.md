# UC-1: Sign up
### Primary actor: User
### Basic Flow:
1. User opens program up
2. User sees log in / sign up options
3. User clicks on sign up option
4. System shows sign up form instead of options
5. User enters phone number
6. User enters password
7. User confirms password
8. User presses submit button
9. System logs user in

### Alternative Flows: 
2a. User's authorized:
1. System shows bank account

2b. User clicks on sign in option
1. System performs **Log In** since step 4

8a. User enters an invalid data
1. System makes submit button disabled
2. System displays error message

---

# UC-2: Sign in
### Primary actor: User
### Basic Flow:
1. User opens program up
2. User sees log in / sign up options
3. User clicks on sign in option
4. System shows sign in form instead of options
5. User enters phone number
6. User enters password
7. User presses submit button
8. System logs user in

### Alternative Flows:
2a. User's authorized:
1. System shows bank account

2b. User clicks on sign up option
1. System performs **Sign Up** since step 4

8a. User enters an invalid data
1. System makes submit button disabled
2. System displays error message