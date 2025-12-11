import {Item} from '../../models/item.model';

export class ItemSecondaryAbiSearchServiceMock {

  public fields: Array<Partial<Item>> = [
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
