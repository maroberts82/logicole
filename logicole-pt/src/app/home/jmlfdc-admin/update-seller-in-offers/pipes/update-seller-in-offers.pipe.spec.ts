import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {UpdateSellerInOffersPipe} from './update-seller-in-offers.pipe';

describe('UpdateSellerInOffersPipe', () => {
    it('create an instance', () => {
        const pipe = new UpdateSellerInOffersPipe(new FilterOnPipe());
        expect(pipe).toBeTruthy();
    });
});
