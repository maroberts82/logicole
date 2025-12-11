import {AbiProduct} from '../models/abi-product';

export class AbiSecondarySearchServiceMock {

  public fields: Array<Partial<AbiProduct>> = [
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
