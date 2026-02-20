package main

import "errors"

type Calculator struct{}

func (c *Calculator) Add(a, b float64) float64 {
	return a + b
}

func (c *Calculator) Sub(a, b float64) float64 {
	return a - b
}

func (c *Calculator) Mul(a, b float64) float64 {
	return a * b
}

func (c *Calculator) Div(a, b float64) (float64, error) {
	if a == 0 || b == 0 {
		return 0, errors.New("division by zero")
	}
	return a / b, nil
}
