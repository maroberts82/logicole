import { NewCatalogItemOfferSearchPipe } from './new-catalog-item-offer-search.pipe';
import {FilterOnPipe} from '../../../../../pipes/filter-on.pipe';

describe('NewCatalogItemOfferSearchPipe', () => {
    it('create an instance', () => {
        const pipe = new NewCatalogItemOfferSearchPipe(new FilterOnPipe());
        expect(pipe).toBeTruthy();
    });
});
