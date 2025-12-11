import {ListItem} from './list-item.model';

export class BuyerList {
  public id: string;
  public buyerRef: any;
  public createdBy: string;
  public createdDate: Date;
  // public keepItemsInList: boolean;
  public listItems: Array<ListItem> = [];
  public title: string;

  constructor(obj?: BuyerList) {
    this.id = obj && obj.id;
    this.buyerRef = obj && obj.buyerRef;
    this.createdBy = obj && obj.createdBy;
    this.createdDate = obj && obj.createdDate;
    this.listItems = obj && obj.listItems;
    this.title = obj && obj.title;
  }
}

export const BUYER_LISTS_MOCK: BuyerList[] = [
  {
    id: '73264342534',
    buyerRef: {id: '634275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube1'
        },
        requestedQuantity: 55,
        CartRef: null
      }
    ],
    title: 'Items for Replenishment'
  },
  {
    id: '7326434642534',
    buyerRef: {id: '63ds275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube2'
        },
        requestedQuantity: 25,
        CartRef: null
      }
    ],
    title: 'Passthrough Items'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 1'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 2'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 3'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 4'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 5'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 6'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 7'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 8'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 9'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 10'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 11'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 12'
  },
  {
    id: '73454342534',
    buyerRef: {id: '6345275'},
    createdBy: 'Becky',
    createdDate: null,
    listItems: [
      {
        id: '3865',
        addedBy: 'Becky',
        addedDate: null,
        inventoryRecordRef: '938',
        customerItemSourcing: {
          id: '39865',
          sellerName: 'ABC',
          productDescription: 'Test Tube3'
        },
        requestedQuantity: 34,
        CartRef: null
      }
    ],
    title: 'My Wish List 13'
  }
];
