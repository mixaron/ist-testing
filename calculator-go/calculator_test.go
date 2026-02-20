package main

import "testing"

func TestCalculator_Add(t *testing.T) {
	c := Calculator{}

	tests := []struct {
		name     string
		a, b     float64
		expected float64
	}{
		{"positive numbers", 10, 5, 15},
		{"negative numbers", -10, -5, -15},
		{"mixed numbers", -10, 5, -5},
		{"zeros", 0, 0, 0},
	}

	for _, tt := range tests {
		tt := tt
		t.Run(tt.name, func(t *testing.T) {
			result := c.Add(tt.a, tt.b)
			if result != tt.expected {
				t.Errorf("Add(%v, %v) = %v; want %v",
					tt.a, tt.b, result, tt.expected)
			}
		})
	}
}

func TestCalculator_Sub(t *testing.T) {
	c := Calculator{}

	tests := []struct {
		name     string
		a, b     float64
		expected float64
	}{
		{"positive numbers", 10, 5, 5},
		{"negative numbers", -10, -5, -5},
		{"mixed numbers", 10, -5, 15},
		{"zeros", 0, 0, 0},
	}

	for _, tt := range tests {
		tt := tt
		t.Run(tt.name, func(t *testing.T) {
			result := c.Sub(tt.a, tt.b)
			if result != tt.expected {
				t.Errorf("Sub(%v, %v) = %v; want %v",
					tt.a, tt.b, result, tt.expected)
			}
		})
	}
}

func TestCalculator_Mul(t *testing.T) {
	c := Calculator{}

	tests := []struct {
		name     string
		a, b     float64
		expected float64
	}{
		{"positive numbers", 10, 5, 50},
		{"multiply by zero", 10, 0, 0},
		{"negative numbers", -10, -5, 50},
		{"mixed numbers", -10, 5, -50},
	}

	for _, tt := range tests {
		tt := tt
		t.Run(tt.name, func(t *testing.T) {
			result := c.Mul(tt.a, tt.b)
			if result != tt.expected {
				t.Errorf("Mul(%v, %v) = %v; want %v",
					tt.a, tt.b, result, tt.expected)
			}
		})
	}
}

func TestCalculator_Div(t *testing.T) {
	c := Calculator{}

	tests := []struct {
		name        string
		a, b        float64
		expected    float64
		expectError bool
	}{
		{"normal division", 10, 5, 2, false},
		{"division by zero", 10, 0, 0, true},
		{"negative numbers", -10, -5, 2, false},
		{"mixed numbers", -10, 5, -2, false},
	}

	for _, tt := range tests {
		tt := tt
		t.Run(tt.name, func(t *testing.T) {
			result, err := c.Div(tt.a, tt.b)

			if tt.expectError {
				if err == nil {
					t.Errorf("expected error, got nil")
				}
				return
			}

			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}

			if result != tt.expected {
				t.Errorf("Div(%v, %v = %v want %v",
					tt.a, tt.b, result, tt.expected)
			}
		})
	}
}
