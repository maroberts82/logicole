import {AbiProduct} from './abi-product';

export interface AbiSearchResults {
  total: number;
  hits: {
    fields: AbiProduct[]
  };
  aggregations: any;
}
