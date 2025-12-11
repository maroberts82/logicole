export enum FundingSourceType {
  SUPPLEMENTAL = 'Supplemental',
  LOG = 'Log',
  STOCK = 'Stock',  // same as LOG
  CUSTOMER = 'Customer',
  ADMINISTRATIVE = 'Administrative',  // same as CUSTOMER
  TRANSPORTATION = 'Transportation',
  // TODO: get value from Configuration collection
  STOCK_4930 = '4930', // if MAC is 4930, then Fund is Stock(SMAS only)
}

