import {TestBed} from '@angular/core/testing';

import {AssetWarrantyService} from './asset-warranty.service';

describe('AssetWarrantyService', () => {
  beforeEach(() => TestBed.configureTestingModule({}));

  it('should be created', () => {
    const service: AssetWarrantyService = TestBed.inject(AssetWarrantyService);
    expect(service).toBeTruthy();
  });
});
