export enum IconDisplayMode { Content, MessageBox, Notification, Alert }
export enum BalanceDisplayText {
  // Default
  BALANCE_FORMULA = 'Fund Target Amount + Credits + Reimbursable Sales – (Commitments + Obligations + Surcharges)',
  // Default for SMAS Stock Funds with MainAccountCode of 4930
  BALANCE_FORMULA_4930 = 'Fund Target Amount – (Obligations + Commitments)',
}
