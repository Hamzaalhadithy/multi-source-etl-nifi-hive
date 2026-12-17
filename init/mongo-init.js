// Database name: big25, Collection name: expense (per requirements b & e)
db = db.getSiblingDB('big25');

db.expense.insertMany([
  { exp_id: 1,  empno: 7369, category: "food",       amount: 120.50,  exp_date: "2026-10-01" },
  { exp_id: 2,  empno: 7499, category: "appliances", amount: 450.00,  exp_date: "2026-10-03" },
  { exp_id: 3,  empno: 7521, category: "food",       amount: 85.00,   exp_date: "2026-10-05" },
  { exp_id: 4,  empno: 7566, category: "travel",     amount: 650.00,  exp_date: "2026-10-08" },
  { exp_id: 5,  empno: 7654, category: "food",       amount: 95.25,   exp_date: "2026-10-10" },
  { exp_id: 6,  empno: 7698, category: "appliances", amount: 780.00,  exp_date: "2026-10-12" },
  { exp_id: 7,  empno: 7782, category: "food",       amount: 210.00,  exp_date: "2026-10-15" },
  { exp_id: 8,  empno: 7788, category: "appliances", amount: 890.00,  exp_date: "2026-10-18" },
  { exp_id: 9,  empno: 7839, category: "travel",     amount: 1250.00, exp_date: "2026-10-20" },
  { exp_id: 10, empno: 7844, category: "food",       amount: 60.00,   exp_date: "2026-10-22" },
  { exp_id: 11, empno: 7876, category: "office",     amount: 45.75,   exp_date: "2026-10-25" },
  { exp_id: 12, empno: 7900, category: "appliances", amount: 320.00,  exp_date: "2026-10-28" },
  { exp_id: 13, empno: 7902, category: "food",       amount: 180.00,  exp_date: "2026-11-01" },
  { exp_id: 14, empno: 7934, category: "appliances", amount: 510.00,  exp_date: "2026-11-04" },
  { exp_id: 15, empno: 7499, category: "food",       amount: 140.00,  exp_date: "2026-11-06" },
  { exp_id: 16, empno: 7698, category: "food",       amount: 195.00,  exp_date: "2026-11-08" }
]);
