# Initial Admin Setup

1. Create the account normally through `POST /api/auth/signup`.
2. Promote that account directly in the existing MySQL `bloodbank` database:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

Only a database administrator should run this statement. Signup always creates `USER` accounts and the application has no endpoint that can promote a user.
