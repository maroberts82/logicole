import {AbiProduct} from '../models/abi-product';

export class AbiProductSelectionServiceMock {

  public products: Array<Partial<AbiProduct>> = [
    {
      productImages: ['/assets/images/imageNotAvailable.jpg'],
      productGroup: 'test',
      productSubstituteGroup: 'test',
      longItemDescription : 'test'
    },
    {
      productImages: ['/assets/images/imageNotAvailable.jpg'],
      productGroup: 'test',
      productSubstituteGroup: 'test',
      longItemDescription : 'test'
    }
  ];

  public paginationProducts: Array<Partial<AbiProduct>> = [
    {
      productImages: ['/assets/images/imageNotAvailable.jpg'],
      productGroup: 'test',
      productSubstituteGroup: 'test',
      longItemDescription : 'test'
    },
    {
      productImages: ['/assets/images/imageNotAvailable.jpg'],
      productGroup: 'test',
      productSubstituteGroup: 'test',
      longItemDescription : 'test'
    }
  ];

  constructor() {
  }

}
