import { IncomingItemSearchPipe } from './incoming-item-search.pipe';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

describe('IncomingItemSearchPipe', () => {
    it('create an instance', () => {
        const pipe = new IncomingItemSearchPipe(new FilterOnPipe());
        expect(pipe).toBeTruthy();
    });
});
