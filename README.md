# Personal Finance Manager
Hamilton Heights Software, LLC has been contracted by The Customer to develop a Personal Finance Manager (PFM) Java application that can run on a MAC or Windows PC. The PFM will be multi-user, allowing the creation of different user accounts, for the purpose of analyzing annual income and expenses.

## Team
**Product Manager & Product Owner:** Mitch Gershonowitz

### Test
- Karl (TL)
- Johir 
- Kyrylo 
- Martin 

### Integration  
- Ayesha (TL)
- Kasia 
- Tasnuva 

### Storage Manager   
- Yasmin (TL)
- Wendy 
- Nathan 
- David 

### Accounts Manager 
- Jeremias (TL)
- Isaac 
- Munif 
- Md 

### Reports and Prediction Manager 
- Tausif (TL)
- Sadeq 
- Meherap 
- Diego

### Validation Manager
- Xuyuan (TL)
- Adil
- Rezaul
- Sushanta


## Code Standards
- Use camelCase or CapitalCase for identifiers. Use ALL_CAPS for constants.
- All classes and methods must be Javadoc-ready.
- Each class’s or method’s primary author must be identified in the Javadoc.
- Each bug fix must be documented in class header with bug number and summary.
- All code must be correct, robust and efficient.
- An Open or Reopened bug must be Fixed or Closed within 7 days.

## Schedule
- July 3 Module functionality summary
- July 3 Javadoc for all modules
- July 3 First standup meeting
- July 10 Alpha build
- July 15 Beta build, Code reviews
- July 17 Final delivery
- July 22 Customer Presentation

## Functional Summary
- All user interaction will be through the console terminal. No GUI is required.
- A user of the PFM first creates a spreadsheet with three columns:
  - Date must be in format MM/DD/YYYY.
  - Category is one of a list of specified phrases describing an income or expense.
  - Amount is the dollar value. Income is positive and expenses are negative.
- The spreadsheet is saved as a CSV file. It represents income and expenses for only one calendar year. The order of the lines is not important. All dates in the file must be of the same year.
- To use the program, a user must create an account with a user name, password, secret question of their choice, and secret answer. The user name and password are required for authentication. The user has the ability to change their password either by supplying their current password, or by answering the secret question correctly. The user may delete their account, which will also delete any data they previously uploaded. User information is stored between sessions. The password needs to be stored between sessions, but must be obfuscated or encrypted in some manner. When a password is requested for entry, it is okay not to replace the characters with asterisks, as this is not possible with a console.
- Once authenticated, the user can direct the program to read in their income and expense CSV file from a FQPN with name YYYY.csv. The program previews and validates the file. The user then allows the program to continue to read it in. Once the file is read in, it is stored between sessions. The user can load multiple years-worth of income and expense statements (each in a separate file). If an income and expense statement is loaded for a year that already exists for that user, the user is warned and can either cancel or overwrite the existing year’s data. If a file contains invalid data records, the user can choose to have the program ignore the invalid data or cancel the operation and fix the CSV file.
- The user can choose to analyze any year’s data. The analysis will summarize the user’s transactions per month by determining monthly income minus expenses, and providing totals of each category for the year, along with overall budget performance in a meaningful report.
The analysis can be printed out to the screen or to a CSV file for further manipulation on a spreadsheet.
- The program should also be able to perform one or more simple What If calculations at the user’s request. For example, for a deficit budget, the user should be able to ask how much to reduce their monthly or annual Entertainment purchases to have a break-even budget. Similarly, for a surplus budget, the user should be able to ask how much more they could spend on Appearance.

## Line Items
### Income
- Compensation: Net pay after taxes and other deductions
- Allowance: Contributions from others, including financial aid
- Investments: Unearned income after taxes
- Other: Any other income
### Expenses
- Home: Rent, mortgage, repairs, furniture, housewares, insurance, cleaning
- Utilities: Gas, electric, phone, ISP for home
- Food: Groceries, non-entertainment meals
- Appearance: Clothing, grooming
- Work: Unreimbursed business expenses, uniforms, work-related services
- Education: Tuition, tutors, supplies
- Transportation: Taxis, transit fares, personal vehicle (insurance, lease, fuel, repairs)
- Entertainment: Subscriptions, dining out, admissions, gifts, vacations
- Professional Services: Unreimbursed medical, lawyers, consultants
- Other: All other expenses

