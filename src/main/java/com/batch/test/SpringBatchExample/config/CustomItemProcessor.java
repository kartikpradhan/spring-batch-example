package com.batch.test.SpringBatchExample.config;

import org.springframework.batch.item.ItemProcessor;

import com.batch.test.SpringBatchExample.model.Product;

public class CustomItemProcessor implements ItemProcessor<Product, Product> {

	@Override
	public Product process(Product item) throws Exception {

		// calculate discounted price

		try {
			int discountPer = Integer.parseInt(item.getDiscount());
			double origPrice = Double.parseDouble(item.getPrice());
			double discountPrice = (discountPer / 100) * origPrice;
			double finalPrice = origPrice - discountPrice;
			item.setDiscountedPrice(String.valueOf(finalPrice));
			//item.setDiscountedPrice(String.valueOf(100));
			System.out.println(item);
		} catch (Exception e) {

			e.printStackTrace();
		}

		return item;
	}

}
